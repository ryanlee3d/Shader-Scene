#version 430

layout (vertices = 4) out;

in vec2 tc[];
out vec2 tcs_out[];

uniform float terrainTessOuter;
uniform float terrainTessInner;

void main(void)
{
    if (gl_InvocationID == 0)
    {
        gl_TessLevelOuter[0] = terrainTessOuter;
        gl_TessLevelOuter[1] = terrainTessOuter;
        gl_TessLevelOuter[2] = terrainTessOuter;
        gl_TessLevelOuter[3] = terrainTessOuter;
        gl_TessLevelInner[0] = terrainTessInner;
        gl_TessLevelInner[1] = terrainTessInner;
    }

    tcs_out[gl_InvocationID] = tc[gl_InvocationID];
    gl_out[gl_InvocationID].gl_Position = gl_in[gl_InvocationID].gl_Position;
}
