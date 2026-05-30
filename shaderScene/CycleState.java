package shaderScene;

import org.joml.Vector3f;

public class CycleState
{
    Vector3f sunPos;
    Vector3f moonPos;
    boolean isDay;
    float starScale;
    boolean cloudsVisible;
    float cloudScale;
    boolean useStormGround;
	boolean fogVisible;
    float flowerScale;
    float waterLevel;
    float t;

    public CycleState(Vector3f sunPos, Vector3f moonPos, boolean isDay, float starScale,
           boolean cloudsVisible, float cloudScale, boolean useStormGround,
           boolean fogVisible, float flowerScale, float waterLevel, float t)
	{
		this.sunPos = sunPos;
		this.moonPos = moonPos;
		this.isDay = isDay;
		this.starScale = starScale;
		this.cloudsVisible = cloudsVisible;
		this.cloudScale = cloudScale;
		this.useStormGround = useStormGround;
		this.fogVisible = fogVisible;
		this.flowerScale = flowerScale;
		this.waterLevel = waterLevel;
		this.t = t;
	}
}