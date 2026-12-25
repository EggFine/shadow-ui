package com.eggfine.shadow.ui

// The material and the ink use the exact same rounded rectangle, expressed in
// units of bar height. shape = (outer corner radius, control inset).
private const val GEOMETRY = """
uniform float3 motion;
uniform float2 shape;
uniform float day;

float bell(float x) { return exp(-x*x); }

// Outward unit normal and signed distance. Each corner is tangent to both sides.
float3 rounded(float2 p, float2 halfSize, float radius) {
    float r = min(radius,min(halfSize.x,halfSize.y));
    float2 q = abs(p) - (halfSize-r);
    float2 v = max(q,0.);
    float len = length(v);
    float2 n = len > .00001 ? v/len : (q.x > q.y ? float2(1.,0.) : float2(0.,1.));
    return float3(n*sign(p),len + min(max(q.x,q.y),0.) - r);
}

float3 tile(float2 p, float cell) {
    float gap = shape.y - clamp(motion.z,0.,1.)*.015;
    return rounded(p, float2(max(.05,cell-gap),.5-gap), shape.x-gap);
}
"""

// frame = render width, bar height, horizontal page margin, top gutter (px).
// light = two independent incident directions and the energy of a page change.
internal const val NAVIGATION_SHADER = GEOMETRY + """
uniform shader page;
uniform float4 frame;
uniform float3 light;

float3 refractPage(float2 uv, float2 split) {
    return float3(page.eval(uv+split).r,page.eval(uv).g,page.eval(uv-split).b);
}

half4 main(float2 p) {
    float h = frame.y;
    float px = 1./h;
    float extent = (.5*frame.x-frame.z)/h;
    float cell = extent/motion.y;
    float2 q = (p-float2(frame.x*.5,frame.w+.5*h))/h;
    float3 bar = rounded(q,float2(extent,.5),shape.x);
    float clipAlpha = 1.-smoothstep(-.68*px,.68*px,bar.z);
    float mode = smoothstep(.16,.82,day);
    float depth = clamp(motion.z,0.,1.);
    float release = light.z;
    float center = (motion.x-.5)*2.*extent;
    float2 local = q-float2(center,0.);
    float x = local.x / cell;
    float pos = center / extent;
    float3 glass = tile(local,cell);
    float d = -glass.z;
    float cover = smoothstep(-.65*px,.65*px,d);
    float key = light.x-.34*pos+.34*release;
    float fill = light.y+.25*pos-.28*depth;

    // The glass casts a contact shadow and a soft, split caustic beyond the rail.
    float3 baseShadow = rounded(q-float2(.014*key,.032),float2(extent,.5),shape.x);
    float drop = max(0.,baseShadow.z);
    float shadow = (.015*bell(drop/.038)+.038*bell(drop/.128))*mode;
    float3 under = float3(.13,.17,.21)*shadow;
    float focus = .4+.28*key;
    float ref = bell((x-focus+.91*(q.y-.5))/.46)*bell((q.y-.476)/.117);
    float glimmer = ref*(.44+.26*fill+.23*depth+.27*release);
    float3 castColor = mix(float3(.25,.73,1.),float3(.65,.49,.94),smoothstep(-.52,.63,fill));
    float beamAlpha = glimmer*mix(.36,.48,mode);
    float4 outside = float4(mix(under,castColor,beamAlpha),mix(shadow,1.,beamAlpha));
    if (clipAlpha < .001) return half4(outside);

    // Background light passes through the polished outer rim and the inner bevel.
    float outerSlope = bell((bar.z+.024)/.062);
    float slope = bell((d-.036)/.075);
    float2 delta = -bar.xy*outerSlope*.128-glass.xy*slope*(.12+.042*depth);
    float2 uv = p+h*(delta-local*(.045+.065*depth)*cover);
    float3 scene = refractPage(uv,delta*h*.105);
    float3 sky = float3(.58,.80,1.);
    float3 warm = float3(1.,.84,.59);
    float3 white = float3(.98,.995,1.);
    float3 rail = mix(float3(.070,.084,.101),float3(1.,1.,1.),mode);
    rail = mix(rail,scene,.236);
    float collar = bell((q.x+extent-.47+bar.y*.23)/.51)
                 + bell((q.x-extent+.54+bar.y*.3)/.68);
    float rim = .06+.3*collar+.12*bell((q.x+.48*key)/.73);
    rail += white*rim*bell((bar.z+.008)/(.005+px*.56));
    rail += sky*rim*.09*bell((bar.z+.032)/.081);
    rail -= mode*float3(.058,.044,.035)*bell(bar.z/(.008+px));

    // A white surface makes transmitted color visible through the shadow.
    // The two pools are tied to opposite corners, with different focal lengths.
    float2 shadeShift = float2(.036*key,.035+.016*depth);
    float shadowD = max(0.,tile(local-shadeShift,cell).z);
    float contact = .054*bell(shadowD/.037)+.042*bell(shadowD/.133);
    float spill = bell((x+.81+.14*key)/.43)*bell((q.y+.35-.11*fill)/.30)
                + bell((x-.87+.09*fill)/.45)*bell((q.y-.28-.1*key)/.34);
    rail -= contact*mix(float3(.32,.35,.38),float3(.76,.69,.61),mode);
    float3 ice = mix(float3(.18,.66,1.),float3(.52,.43,1.),.45+.37*fill);
    float3 sun = mix(float3(.42,.78,1.),float3(1.,.66,.32),smoothstep(-.5,.9,key));
    // The rays separate as they leave the two convex shoulders of the tile.
    float lobeA = bell((x+.93-.21*q.y+.1*key)/.39)*bell((q.y+.25-.19*fill)/.24);
    float lobeB = bell((x-1.10+.57*q.y-.15*fill)/.38)*bell((q.y-.23+.16*key)/.25);
    float caustic = bell((x-.9+.54*(q.y-.24)-.14*fill)/.18)*bell((q.y-.27+.15*key)/.22);
    rail -= mode*spill*float3(.052,.029,.008)*(.91+.23*key);
    rail += (1.-mode)*spill*sky*(.033+.012*fill+.024*depth);
    rail = mix(rail,ice,lobeA*(.16+.066*key+.09*depth)*(.68+.32*mode));
    rail = mix(rail,castColor,lobeB*(.245+.11*fill+.10*release)*(.67+.33*mode));
    rail += caustic*sun*(.12+.06*key);

    // Smoked glass. Each incident light is reflected by the local surface
    // normal. The broad inner reflections are distinct from the narrow rim.
    float2 n = glass.xy;
    float2 keyDir = normalize(float2(-.87+.65*key,-1.));
    float2 fillDir = normalize(float2(.66+.63*fill,1.));
    float specA = pow(max(dot(n,keyDir),0.),13.);
    float specB = pow(max(dot(n,fillDir),0.),15.);
    float faceLeft = bell((x+.76-.26*key+.31*q.y)/.37)*bell((q.y+.32-.21*fill)/.31);
    float faceRight = bell((x-.74+.27*fill+.34*q.y)/.36)*bell((q.y-.28+.13*key)/.30);
    float ca = bell((x+.59-.32*key+.08*q.y)/.25);
    float cb = bell((x-.6+.33*fill+.09*q.y)/.27);
    float diffuseA = (.74+.30*key+.32*depth+.36*release)*faceLeft;
    float diffuseB = (.90+.27*fill+.39*release)*faceRight;
    float3 body = mix(float3(.048,.078,.113),float3(.061,.076,.105),mode);
    body += (scene-mix(float3(.053),float3(.963),mode))*mix(.19,.092,mode);
    body += float3(.042,.046,.051)*(.5-q.y);
    body += mix(ice,white,.39)*diffuseA*.47;
    body += mix(castColor,white,.29)*diffuseB*.44;
    float halo = bell((d-.047)/.122);
    float crescent = bell((d-.044-.021*key)/.026)*faceLeft
                   + bell((d-.065-.035*fill)/.04)*faceRight;
    body += mix(ice,sky,.6)*crescent*.33;
    body += float3(.018,.026,.036)*halo;
    float high = .086+.68*specA+.71*specB+.71*ca*max(-n.y,0.)+.69*cb*max(n.y,0.);
    float3 shade = mix(sky,white,.58+.19*mode);
    body += shade*high*.80*bell((d-.012)/(.004+.51*px));
    body += sky*high*.17*bell((d-.042)/(.008+.4*px));
    body += shade*high*.12*halo;
    body += warm*specB*bell((d-.028)/.016)*(.30+.17*fill);
    body += sun*faceRight*bell((d-.064+.02*key)/.014)*(.19+.16*key);
    float3 color = mix(rail,body,cover);
    return half4(mix(outside,float4(clamp(color,0.,1.),1.),clipAlpha));
}
"""

// Apply contrast at the optical boundary, including halfway across a glyph.
// The host supplies the actual icon colors on the clear portion of the rail.
internal const val NAVIGATION_INK = GEOMETRY + """
uniform shader ink;
uniform float2 bounds;

half4 main(float2 p) {
    float2 local = (p-float2(motion.x,.5)*bounds)/bounds.y;
    float cell = .5*bounds.x/(motion.y*bounds.y);
    float3 lens = tile(local,cell);
    float mask = 1.-smoothstep(-.68,.68,lens.z*bounds.y);
    float2 rel = local/float2(cell*2.,1.);
    float2 bend = local*bounds.y*exp(-7.*dot(rel,rel))*.125*motion.z;
    half4 source = ink.eval(p-bend);
    float3 bright = float3(.978,.991,1.)*source.a;
    float amount = smoothstep(.16,.82,day)*mask;
    return half4(mix(source.rgb,bright,amount),source.a);
}
"""
