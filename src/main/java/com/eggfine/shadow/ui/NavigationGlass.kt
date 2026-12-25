package com.eggfine.shadow.ui

// The active tab bends a single edge across the page.
// Frame: width, interactive height, content margin, top diffusion gutter.
internal const val NAVIGATION_SHADER = """
uniform shader page;
uniform float4 frame;
uniform float3 motion;
uniform float3 light;
uniform float day;

float gaussian(float x) { return exp(-x*x); }
float capsule(float x, float halfWidth, float softness) {
    return 1.-smoothstep(halfWidth-softness,halfWidth+softness,abs(x));
}

half4 main(float2 p) {
    float height = frame.y;
    float px = 1./height;
    float span = frame.x-2.*frame.z;
    float mid = frame.z + motion.x*span;
    float x = (p.x-mid)/height;
    float y = (p.y-frame.w)/height;
    float theme = smoothstep(.15,.87,day);
    float press = clamp(motion.z,0.,1.);
    float pulse = light.z;
    float key = light.x;
    float fill = light.y;
    float at = (motion.x-.5)*2.;
    float2 q = float2(x,y);
    float edgeFade = smoothstep(0.,frame.z*1.7,min(p.x,frame.x-p.x));
    float3 base = mix(float3(.035,.043,.055),float3(.949,.957,.969),theme);
    float3 ink = mix(float3(.953,.968,.984),float3(.065,.083,.105),theme);
    float3 silver = mix(float3(.57,.75,.84),float3(.31,.43,.5),theme);
    float3 white = float3(1.);
    // An optically curved lip is part of the page. Its center follows the
    // finger, but the direction of illumination remains in window coordinates.
    float width = .36+.055*press;
    float sag = (.075+.041*press+.019*pulse)*gaussian(x/width);
    float lip = .006+sag;
    float z = y-lip;
    float slope = -2.*x*sag/(width*width);
    float2 normal = normalize(float2(slope,-1.));
    float profile = gaussian((z-.018)/.052);
    float2 offset = -normal*profile*(.077+.037*press);
    float d = length(float2(x*.76,(y-.57)*1.4));
    offset -= q*gaussian(d/.72)*(.06+.031*press);
    float2 uv = p+offset*height;
    float3 glass = page.eval(uv).rgb;
    float3 surface = mix(base,glass,.14+.09*gaussian(d/.88));
    float clearAlpha = smoothstep(-.30,.11,y) * (1.-smoothstep(1.,1.11,y));
    float3 color = surface;
    float weight = edgeFade*(1.-.82*gaussian(x/.22));
    float spread = .27+.12*key;
    float l = gaussian((x+.41+.11*at-.085*key)/spread);
    float r = gaussian((x-.38+.1*at-.105*fill)/.25);
    float bounce = .44*l+.55*r;
    float pool = gaussian((z-.039)/.081)*(l+r)*(.09+.058*press+.04*pulse);
    color = mix(color, silver, pool);
    color = mix(color, white, (.3+.35*bounce)*gaussian((z-.018)/(.008+.65*px))*weight);
    color = mix(color, ink, (.104+.23*bounce)*weight*gaussian(z/(.007+px*.32)));
    float reflection = gaussian((z-.027-.014*fill)/.026)*gaussian((x-.28*key)/.27);
    color = mix(color,white,reflection*.47);
    // Short graphite glint anchored in the dip; no filled selection block.
    float mark = capsule(x,.151+.046*press+.018*pulse,.024)*
        (1.-smoothstep(.008,.01+px,abs(z+.002)));
    color = mix(color,ink,mark*.98);
    color = mix(color,white,.17*gaussian((x+.18+.18*key)/.16)*gaussian((z-.056)/.11));
    color = mix(color,silver,.067*gaussian(x/.48)*gaussian((z-.09)/.12));
    return half4(color*clearAlpha,clearAlpha);
}
"""

// Keep the app's ink and shift it only slightly during a drag.
internal const val NAVIGATION_INK = """
uniform shader ink;
uniform float2 bounds;
uniform float3 motion;
half4 main(float2 p) {
    float2 shift = p-float2(motion.x,.5)*bounds;
    float2 rel = shift/float2(bounds.x/motion.y,bounds.y);
    return ink.eval(p-shift*exp(-8.*dot(rel,rel))*.076*motion.z);
}
"""
