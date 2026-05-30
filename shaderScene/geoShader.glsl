#version 430

layout (triangles) in;
layout (triangle_strip, max_vertices = 3) out;

in vec2 tc[];
in vec3 varyingNormal[];
in vec3 varyingLightDir[];
in vec3 varyingVertPos[];
in vec4 shadow_coord[];
in vec3 varyingTangent[];

out vec2 geo_tc;
out vec3 geo_varyingNormal;
out vec3 geo_varyingLightDir;
out vec3 geo_varyingVertPos;
out vec4 geo_shadow_coord;
out vec3 geo_varyingTangent;

uniform float time;

void main(void)
{
    int phase = int(floor(time * 8.0)) % 2;
    int triangleID = gl_PrimitiveIDIn % 2;

    if (triangleID != phase)
    {
        return;
    }

    for (int i = 0; i < 3; i++)
    {
        geo_tc = tc[i];
        geo_varyingNormal = varyingNormal[i];
        geo_varyingLightDir = varyingLightDir[i];
        geo_varyingVertPos = varyingVertPos[i];
        geo_shadow_coord = shadow_coord[i];
        geo_varyingTangent = varyingTangent[i];

        gl_Position = gl_in[i].gl_Position;
        EmitVertex();
    }

    EndPrimitive();
}