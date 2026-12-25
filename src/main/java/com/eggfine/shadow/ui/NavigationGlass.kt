package com.eggfine.shadow.ui

// Coordinates and optical distances are normalized by the bar's height.
// frame = render width, bar height, horizontal margin, top inset (px)
// motion = physical tab center (0..1), tab count, interaction depth (0..1)
internal const val NAVIGATION_SHADER = """
uniform shader page;
uniform float4 frame;
uniform float3 motion;
uniform float day;

float bell(float x) { return exp(-x*x); }

// Outward normal and signed distance to a round-ended lens.
float3 profile(float2 xy, float halfWidth, float radius) {
    float span = max(0., halfWidth-radius);
    float2 axis = float2(clamp(xy.x,-span,span),0.);
    float2 delta = xy-axis;
    float r = length(delta);
    return float3(delta / max(.0001,r), r-radius);
}

// The source has been blurred continuously by the inner RenderEffect.
// Separate the color paths only at curved refracting surfaces.
float3 frost(float2 uv, float2 split) {
    return float3(page.eval(uv+split).r, page.eval(uv).g, page.eval(uv-split).b);
}

half4 main(float2 p) {
    float h = frame.y;
    float bar = (.5*frame.x-frame.z)/h;
    float2 q = (p - float2(frame.x*.5,frame.w+.5*h))/h;
    float px = 1./h;
    float mode = smoothstep(.12,.88,day);
    float depth = clamp(motion.z,0.,1.);
    float3 shell = profile(q,bar,.5);
    float rim = -shell.z;
    float edge = smoothstep(-px*.7,px*.7,rim);
    float drop = profile(q-float2(0.,.043),bar,.50).z;
    float shadow = (.031*bell(max(drop,0.)/.035) + .052*bell(max(drop,0.)/.112))*(.59+.41*mode);
    float3 below = float3(.09,.18,.27)*shadow;
    if (edge < .001) return half4(below,shadow);

    // The moving lens has a meniscus that expands just under the finger.
    float cell = bar/motion.y;
    float r = min(.405+.031*depth,cell*.91);
    float halfWidth = max(r,min(cell-.048,cell*(.846+.074*depth)));
    float centerX = (motion.x-.5)*2.*bar;
    float2 local = q-float2(centerX,0.);
    float3 lens = profile(local,halfWidth,r);
    float d = -lens.z;
    float inLens = smoothstep(-px,px,d);
    float shellSlope = bell((rim-.027)/.078);
    float slope = bell((d-.027)/(.065+.018*depth));
    float2 bend = -shell.xy*shellSlope*.125
                 -lens.xy*slope*(.106+.042*depth)
                 -inLens*local*(.042+.064*depth);
    float2 spectral = (shell.xy*shellSlope+lens.xy*slope)*.014*h;
    float2 uv = p + h*bend;
    float3 scene = frost(uv,spectral);

    // Light arriving from the upper left and an opposing, warmer bounce.
    // The normals, not a moving texture or a clock, determine the glints.
    float3 cold = float3(.56,.83,1.);
    float3 milk = float3(.96,.99,1.);
    float3 warm = float3(1.,.84,.63);
    float outerKey = pow(max(dot(shell.xy,float2(-.59,-.807)),0.),7.);
    float outerFill = pow(max(dot(shell.xy,float2(.47,.883)),0.),10.);
    float edgePool = bell((q.x+bar-.78+q.y*.44)/.49)
                   + .87*bell((q.x-bar+.64+q.y*.27)/.48);
    float reflection = .081 + .47*outerKey + .31*outerFill + .49*edgePool;
    float3 ground = mix(float3(.068,.082,.098),float3(.989,.994,1.),mode);
    float3 color = mix(ground,scene,.265+.14*inLens);
    float shade = clamp(.5-q.y,0.,1.);
    color += (.024*shade + .008*bell((q.x+.6)/1.1))*cold*(1.-mode);
    color += reflection*cold*.078*bell((rim-.02)/.103);
    color += reflection*milk*.65*bell((rim-.008)/(.004+.56*px));
    color += reflection*cold*.19*bell((rim-.039)/(.006+.57*px));
    color -= float3(.20,.148,.108)*mode*bell(rim/(.011+px));
    color -= float3(.075,.055,.04)*mode*bell((rim-.041)/.042)*(.7+.5*q.y);

    float2 n = lens.xy;
    float location = centerX/bar;
    float2 incident = normalize(float2(-.55-.52*location,-.86));
    float2 returnRay = normalize(float2(.31-.64*location,.79));
    float key = pow(max(dot(n,incident),0.),10.);
    float bounce = pow(max(dot(n,returnRay),0.),14.);
    float x = local.x / halfWidth;
    float pool = bell((x+.57+local.y*.39+.35*location)/.23)
               + .87*bell((x-.68+local.y*.62+.24*location)/.187);
    float glint = .065+.67*key+.58*bounce+.77*pool;
    float air = 1.-.67*mode;
    float volume = sqrt(max(0.,1.-pow(clamp(1.-d/r,0.,1.),2.)));
    float3 body = mix(float3(.088,.134,.181),float3(.768,.841,.902),mode);
    color = mix(color,body,inLens*(.36+.21*volume));
    float streak = bell((x+.28+local.y*.86+.28*location)/.34);
    float softness = bell((d-.064)/.148);
    // Broad, uneven diffusion and shallow secondary reflection inside the rim.
    color += air*cold*(.071+.038*depth)*streak*bell(local.y/.4);
    color += air*glint*(.127+.068*depth)*cold*softness;
    color += inLens*cold*(.028+.02*depth)*shade;
    color += air*milk*glint*.66*bell((d-.012)/(.004+.53*px));
    color += air*cold*glint*.24*bell((d-.046)/(.007+.54*px));
    color += warm*.41*bounce*bell((d-.038)/.02)*bell((x-.48+location*.25)/.29);
    color += air*float3(.08,.16,.22)*bell((x-.19-local.y)/.21)*bell((d-.015)/.05);
    color -= (.026+.017*mode)*float3(.89,.67,.52)*bell((d+.024)/.035);
    color -= mode*float3(.205,.155,.107)*bell((d-.001)/(.009+px));
    color -= mode*float3(.09,.067,.036)*bell((d-.057)/.067)*(.64+.67*q.y);
    return half4(mix(below,clamp(color,0.,1.),edge), mix(shadow,1.,edge));
}
"""

// The foreground and the backdrop have different focal distances. The text
// stays pixel aligned at rest; dragging refracts the ink as it crosses the rim.
internal const val NAVIGATION_INK = """
uniform shader ink;
uniform float2 bounds;
uniform float3 motion;
half4 main(float2 p) {
    float2 span = float2(bounds.x/motion.y, bounds.y);
    float2 rel = (p-float2(motion.x,.5)*bounds)/span;
    float distance2 = dot(rel,rel);
    float focus = exp(-7.*distance2);
    float2 bend = rel*span*focus*.129*motion.z;
    return ink.eval(p-bend);
}
"""
