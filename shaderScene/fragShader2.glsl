#version 430

in vec2 tc;
in vec3 varyingColor;
in vec3 varyingNormal;
in vec3 varyingLightDir;
in vec3 varyingVertPos;
in vec4 shadow_coord;
in vec3 varyingTangent;

out vec4 fragColor;

layout (binding = 0) uniform sampler2D samp;
layout (binding = 1) uniform sampler2DShadow shadowTex;
layout (binding = 2) uniform sampler2D normalMap;
layout (binding = 3) uniform samplerCube skybox;

uniform int useVertexColor;
uniform int lightingEnabled;
uniform int useNormalMap;
uniform int useEnvMap;

uniform int fogEnabled;
uniform vec3 fogColor;
uniform float fogStart;
uniform float fogEnd;
uniform float alpha;

uniform vec3 globalAmbient;
uniform vec3 lightAmbient;
uniform vec3 lightDiffuse;
uniform vec3 lightSpecular;

uniform vec3 matAmbient;
uniform vec3 matDiffuse;
uniform vec3 matSpecular;
uniform float matShininess;

float lookup(float x, float y)
{
    return textureProj(
        shadowTex,
        shadow_coord + vec4(
            x * 0.001 * shadow_coord.w,
            y * 0.001 * shadow_coord.w,
            -0.01,
            0.0
        )
    );
}

vec3 getNormalFromMap()
{
    vec3 N = normalize(varyingNormal);
    vec3 T = normalize(varyingTangent);
    T = normalize(T - dot(T, N) * N);
    vec3 B = cross(T, N);
    mat3 TBN = mat3(T, B, N);

    vec3 mapN = texture(normalMap, tc).xyz;
    mapN = mapN * 2.0 - 1.0;

    return normalize(TBN * mapN);
}

vec4 applyFog(vec4 baseColor)
{
    if (fogEnabled == 0)
    {
        return baseColor;
    }

    float dist = length(varyingVertPos);
    float fogFactor = clamp((fogEnd - dist) / (fogEnd - fogStart), 0.0, 1.0);

    baseColor.rgb = mix(fogColor, baseColor.rgb, fogFactor);
    return baseColor;
}

void main(void)
{
    vec4 finalColor;

    if (useVertexColor == 1)
    {
        finalColor = vec4(varyingColor, 1.0);
        fragColor = applyFog(finalColor);
        return;
    }

    if (useEnvMap == 1)
    {
        vec3 N = normalize(varyingNormal);
        vec3 V = normalize(varyingVertPos);
        vec3 R = reflect(V, N);
        vec4 envColor = texture(skybox, R);
        finalColor = mix(envColor, vec4(0.75, 0.82, 1.0, 1.0), 0.15);
        fragColor = applyFog(finalColor);
        return;
    }

    vec4 textureColor = texture(samp, tc);

    if (lightingEnabled == 0)
    {
        fragColor = applyFog(textureColor);
        return;
    }

    vec3 L = normalize(varyingLightDir);
    vec3 N = (useNormalMap == 1) ? getNormalFromMap() : normalize(varyingNormal);
    vec3 V = normalize(-varyingVertPos);
    vec3 R = reflect(-L, N);

    float cosTheta = max(dot(L, N), 0.0);
    float cosPhi = 0.0;

    if (cosTheta > 0.0)
    {
        cosPhi = pow(max(dot(V, R), 0.0), matShininess);
    }

    float shadowFactor = 0.0;
    float swidth = 2.5;
    vec2 o = mod(floor(gl_FragCoord.xy), 2.0) * swidth;

    shadowFactor += lookup(-1.5 * swidth + o.x,  1.5 * swidth - o.y);
    shadowFactor += lookup(-1.5 * swidth + o.x, -0.5 * swidth - o.y);
    shadowFactor += lookup( 0.5 * swidth + o.x,  1.5 * swidth - o.y);
    shadowFactor += lookup( 0.5 * swidth + o.x, -0.5 * swidth - o.y);
    shadowFactor = shadowFactor / 4.0;

    vec3 ambientTerm  = globalAmbient * matAmbient + lightAmbient * matAmbient;
    vec3 diffuseTerm  = lightDiffuse * matDiffuse * cosTheta;
    vec3 specularTerm = lightSpecular * matSpecular * cosPhi;

    vec3 litColor = textureColor.rgb * ambientTerm;
    litColor += shadowFactor * (textureColor.rgb * diffuseTerm + specularTerm);

    finalColor = vec4(litColor, textureColor.a);
	fragColor = vec4(applyFog(finalColor).rgb, alpha);
}
