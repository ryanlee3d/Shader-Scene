#version 430

layout (location = 0) in vec3 vertPos;
layout (location = 1) in vec2 texCoord;
layout (location = 2) in vec3 attr2;   
layout (location = 3) in vec3 vertNormal;

out vec2 tc;
out vec3 varyingColor;
out vec3 varyingNormal;
out vec3 varyingLightDir;
out vec3 varyingVertPos;
out vec4 shadow_coord;
out vec3 varyingTangent;

uniform mat4 m_matrix;
uniform mat4 v_matrix;
uniform mat4 p_matrix;
uniform mat4 norm_matrix;
uniform mat4 shadowMVP;

uniform vec3 lightPos;
uniform int isTerrain;
uniform int terrainPatchesPerSide;

void main(void)
{
    if (isTerrain == 1)
    {
        vec2 patchTexCoords[] = vec2[](
            vec2(0.0, 0.0), vec2(1.0, 0.0),
            vec2(0.0, 1.0), vec2(1.0, 1.0)
        );

        int x = gl_InstanceID % terrainPatchesPerSide;
        int y = gl_InstanceID / terrainPatchesPerSide;

        tc = vec2(
            (x + patchTexCoords[gl_VertexID].x) / float(terrainPatchesPerSide),
            ((terrainPatchesPerSide - 1 - y) + patchTexCoords[gl_VertexID].y) / float(terrainPatchesPerSide)
        );

        gl_Position = vec4(tc.x - 0.5, 0.0, (1.0 - tc.y) - 0.5, 1.0);

        varyingColor = vec3(0.0);
        varyingNormal = vec3(0.0, 1.0, 0.0);
        varyingLightDir = vec3(0.0);
        varyingVertPos = vec3(0.0);
        varyingTangent = vec3(1.0, 0.0, 0.0);
        shadow_coord = vec4(0.0);
        return;
    }

    vec4 worldPos = m_matrix * vec4(vertPos, 1.0);
    vec4 eyePos   = v_matrix * worldPos;

    varyingVertPos  = eyePos.xyz;
    varyingLightDir = lightPos - varyingVertPos;
    varyingNormal   = mat3(norm_matrix) * vertNormal;
    varyingTangent  = mat3(norm_matrix) * attr2;

    tc = texCoord;
    varyingColor = attr2;

    shadow_coord = shadowMVP * vec4(vertPos, 1.0);
    gl_Position = p_matrix * eyePos;
}
