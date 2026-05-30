#version 430

layout (quads, fractional_even_spacing, ccw) in;

layout (binding = 4) uniform sampler2D heightMap;

uniform mat4 m_matrix;
uniform mat4 v_matrix;
uniform mat4 p_matrix;
uniform mat4 norm_matrix;
uniform mat4 shadowMVP;
uniform vec3 lightPos;

uniform int terrainPatchesPerSide;
uniform float terrainSize;
uniform float terrainHeightScale;

in vec2 tcs_out[];
out vec2 tc;
out vec3 varyingColor;
out vec3 varyingNormal;
out vec3 varyingLightDir;
out vec3 varyingVertPos;
out vec4 shadow_coord;
out vec3 varyingTangent;

float sampleHeight(vec2 uv)
{
    float h = texture(heightMap, uv).r;
    return (h - 0.5) * terrainHeightScale;
}

vec3 buildLocalTerrainPos(vec2 uv)
{
    float x = (uv.x - 0.5) * terrainSize;
    float z = ((1.0 - uv.y) - 0.5) * terrainSize;
    float y = sampleHeight(uv);
    return vec3(x, y, z);
}

void main(void)
{
    vec2 uv = vec2(
        tcs_out[0].x + gl_TessCoord.x / float(terrainPatchesPerSide),
        tcs_out[0].y + (1.0 - gl_TessCoord.y) / float(terrainPatchesPerSide)
    );

    uv = clamp(uv, vec2(0.0), vec2(1.0));
    tc = uv;
    varyingColor = vec3(0.0);

    vec3 localPos = buildLocalTerrainPos(uv);
    vec4 worldPos = m_matrix * vec4(localPos, 1.0);
    vec4 eyePos   = v_matrix * worldPos;

    ivec2 hmSize = textureSize(heightMap, 0);
    vec2 texel = 1.0 / vec2(max(hmSize.x, 1), max(hmSize.y, 1));

    vec2 uvL = clamp(uv - vec2(texel.x, 0.0), vec2(0.0), vec2(1.0));
    vec2 uvR = clamp(uv + vec2(texel.x, 0.0), vec2(0.0), vec2(1.0));
    vec2 uvD = clamp(uv - vec2(0.0, texel.y), vec2(0.0), vec2(1.0));
    vec2 uvU = clamp(uv + vec2(0.0, texel.y), vec2(0.0), vec2(1.0));

    vec3 pL = buildLocalTerrainPos(uvL);
    vec3 pR = buildLocalTerrainPos(uvR);
    vec3 pD = buildLocalTerrainPos(uvD);
    vec3 pU = buildLocalTerrainPos(uvU);

    vec3 tangent = normalize(pR - pL);
    vec3 bitangent = normalize(pU - pD);
    vec3 localNormal = normalize(cross(tangent, bitangent));

    varyingTangent = normalize(mat3(norm_matrix) * tangent);
    varyingNormal = normalize(mat3(norm_matrix) * localNormal);
    varyingVertPos = eyePos.xyz;
    varyingLightDir = lightPos - varyingVertPos;
    shadow_coord = shadowMVP * vec4(localPos, 1.0);

    gl_Position = p_matrix * eyePos;
}
