package shaderScene;

import javax.swing.*;
import java.lang.Math;
import static com.jogamp.opengl.GL4.*;
import com.jogamp.opengl.*;
import com.jogamp.opengl.awt.GLCanvas;
import com.jogamp.opengl.GLContext;
import com.jogamp.opengl.util.Animator;
import com.jogamp.common.nio.Buffers;
import java.nio.*;
import java.awt.event.*;
import java.awt.Image;
import java.awt.image.BufferedImage;
import org.joml.*;

public class scene extends JFrame implements GLEventListener, KeyListener
{
    private GLCanvas myCanvas;
    private int renderingProgram1;
    private int renderingProgram2;
	private int renderingProgram2Geo;
    private int renderingProgram2Tess;
    private int renderingProgramCubeMap;
    private int vao[] = new int[1];
    private int vbo[] = new int[40];
    private int towerTangentVboIndex = 18;
    private int terrainPatchVboIndex = 22;
    private int flowerVboIndex = 23;
    private int waterPlaneVboIndex = 26;
	private int crystalVboIndex = 30;
	private int crystalVertexCount = 24;

    private long startTime;

    private float cameraX, cameraY, cameraZ;
    private Vector3f u = new Vector3f(1,0,0);
    private Vector3f v = new Vector3f(0,1,0);
    private Vector3f n = new Vector3f(0,0,1);
    private float cameraStep = 0.2f;
    private float cameraRot = 0.05f;
	
	private float lightX = -2.0f;
	private float lightY = 5.0f;
	private float lightZ = 2.0f;
	private float lightStep = 0.2f;
    private boolean lightOn = true;
    private boolean showLightMarker = true;
    private boolean followSunLight = true;
    private boolean showAxes = false;

    private int scSizeX, scSizeY;
    private int[] shadowTex = new int[1];
    private int[] shadowBuffer = new int[1];
    private Matrix4f lightVmat = new Matrix4f();
    private Matrix4f lightPmat = new Matrix4f();
    private Matrix4f shadowMVP1 = new Matrix4f();
    private Matrix4f shadowMVP2 = new Matrix4f();
    private Matrix4f biasMat = new Matrix4f();
    private Matrix4f invTrMat = new Matrix4f();

    private int mLoc, vLoc, pLoc, nLoc, sLoc;
    private int useVertexColorLoc;
    private int lightingEnabledLoc;
    private int globalAmbientLoc;
    private int lightPosLoc;
    private int lightAmbientLoc;
    private int lightDiffuseLoc;
    private int lightSpecularLoc;
    private int matAmbientLoc;
    private int matDiffuseLoc;
    private int matSpecularLoc;
    private int matShininessLoc;
    private int lightMVPLoc;

    private int groundTextureDay;
    private int groundTextureStorm;
    private int towerTexture;
    private int starTexture;
    private int cloudTexture;
    private int skyboxTexture;
    private int towerNormalMap;
    private int terrainHeightMap;
    private int flowerTexture;
    private BufferedImage terrainHeightImage;
    private int terrainHeightImageWidth = 0;
    private int terrainHeightImageHeight = 0;

    private float terrainTessOuter = 16.0f;
    private float terrainTessInner = 16.0f;
    private int terrainPatchesPerSide = 64;
    private float terrainSize = 20.0f;
    private float terrainHeightScale = 4.0f;

    private ImportedModel towerObj;
    private ImportedModel starObj;
    private ImportedModel cloudObj;
    private ImportedModel sphereObj;
    private ImportedModel rainDropObj;
    private ImportedModel flowerObj;

    private int numTowerVertices;
    private int numStarVertices;
    private int numCloudVertices;
    private int numSphereVertices;
    private int numRainDropVertices;
    private int numFlowerVertices;
    private float flowerMinY = 0.0f;

    private FloatBuffer vals = Buffers.newDirectFloatBuffer(16);
    private Matrix4f pMat = new Matrix4f();
    private Matrix4f vMat = new Matrix4f();
    private Matrix4f mMat = new Matrix4f();

    private float groundLocX = 0.0f, groundLocY = 0.4f, groundLocZ = 0.0f;
    private float towerLocX = 0.0f, towerLocY = 0.0f, towerLocZ = 0.0f;

    private static final float ORBIT_RADIUS = 7.5f;
    private static final float ORBIT_CENTER_X = 0.0f;
    private static final float ORBIT_CENTER_Y = 1.5f;
    private static final float ORBIT_CENTER_Z = -2.0f;
    private static final float FULL_ROTATION_SECONDS = 16.0f;
	private static final float FOG_START_IN_STORM_CYCLE = FULL_ROTATION_SECONDS * (5.0f / 6.0f);
	private static final float FOG_CLEAR_IN_CLEAR_CYCLE = FULL_ROTATION_SECONDS * (1.0f / 3.0f);

    private static final int CLOUD_COUNT = 3;
    private static final int DROPS_PER_CLOUD = 60;
    private static final int DROPS_PER_BURST = 10;

    private static final int FLOWER_COUNT = 10;
    private static final float FLOWER_FULL_SCALE = 0.017f;
    private static final float FLOWER_WILT_SCALE = 0.006f;
    private static final float FLOWER_GROUND_OFFSET = 0.008f;
    private static final float WATER_MAX_RISE = 0.08f;
	
	private Vector3f[][] rainOffsets = new Vector3f[CLOUD_COUNT][DROPS_PER_CLOUD];
    private float[][] rainStartOffsets = new float[CLOUD_COUNT][DROPS_PER_CLOUD];

    private final float[][] flowerPositions = {
        {-7.0f, -6.0f, 0.15f, 0.10f},
        {-4.8f,  3.7f, 1.80f, 0.12f},
        {-3.2f, -1.8f, 2.60f, 0.08f},
        {-1.4f,  5.6f, 3.40f, 0.14f},
        { 0.8f, -5.2f, 4.10f, 0.09f},
        { 2.2f,  2.8f, 5.00f, 0.13f},
        { 3.9f, -3.4f, 5.70f, 0.07f},
        { 5.5f,  4.8f, 0.90f, 0.11f},
        { 6.8f, -0.6f, 2.20f, 0.15f},
        {-6.1f,  0.9f, 4.60f, 0.06f}
    };

    private final float[][] cloudOffsets = {
        {-4.5f, 3.2f, -2.5f},
        { 0.0f, 3.8f,  0.5f},
        { 4.5f, 3.0f,  2.5f}
    };

    private float[][] starPositions = {
        { 3.0f, 2.0f,  0.0f },
        {-2.0f, 1.5f,  1.0f },
        { 0.0f, 3.0f, -2.0f },
        { 1.5f, 2.5f,  2.0f },
        {-3.5f, 2.2f, -1.5f },
        { 2.8f, 1.8f,  2.7f },
        {-1.2f, 2.9f, -3.0f },
        { 4.0f, 2.1f, -1.0f },
        {-4.2f, 1.7f,  2.3f },
        { 0.8f, 2.6f,  3.2f },
        {-2.7f, 3.1f,  0.5f },
        { 2.2f, 1.9f, -3.4f }
    };

    private float[] globalAmbient = { 0.15f, 0.15f, 0.15f };
    private float[] lightAmbient = { 0.2f, 0.2f, 0.2f };
    private float[] lightDiffuse = { 1.0f, 1.0f, 1.0f };
    private float[] lightSpecular = { 1.0f, 1.0f, 1.0f };

    private float[] groundMatAmbient = { 0.3f, 0.3f, 0.3f };
    private float[] groundMatDiffuse = { 0.8f, 0.8f, 0.8f };
    private float[] groundMatSpecular = { 0.15f, 0.15f, 0.15f };
    private float groundMatShininess = 16.0f;

    private float[] towerMatAmbient = { 0.25f, 0.25f, 0.25f };
    private float[] towerMatDiffuse = { 0.7f, 0.7f, 0.7f };
    private float[] towerMatSpecular = { 0.3f, 0.3f, 0.3f };
    private float towerMatShininess = 20.0f;

    private float[] cloudMatAmbient = {0.05f, 0.05f, 0.05f};
    private float[] cloudMatDiffuse = {0.35f, 0.35f, 0.35f};
    private float[] cloudMatSpecular = {0.15f, 0.15f, 0.15f};
    private float cloudMatShininess = 8.0f;

    private float[] flowerMatAmbient = {0.25f, 0.25f, 0.25f};
    private float[] flowerMatDiffuse = {0.8f, 0.8f, 0.8f};
    private float[] flowerMatSpecular = {0.12f, 0.12f, 0.12f};
    private float flowerMatShininess = 10.0f;

    public scene()
    {
        setTitle("Lab #4 - Shadows and Advanced Techniques");
        setSize(1000, 600);
        myCanvas = new GLCanvas();
        myCanvas.addGLEventListener(this);
        myCanvas.addKeyListener(this);
        add(myCanvas);
        setVisible(true);
        myCanvas.requestFocusInWindow();
        new Animator(myCanvas).start();
    }

    public void init(GLAutoDrawable drawable)
    {
        GL4 gl = (GL4) GLContext.getCurrentGL();

        towerObj  = new ImportedModel("shaderScene/tower.obj");
        starObj   = new ImportedModel("shaderScene/star.obj");
        cloudObj  = new ImportedModel("shaderScene/cloud.obj");
        sphereObj = new ImportedModel("shaderScene/posLightMarker.obj");
        rainDropObj = new ImportedModel("shaderScene/rainDrop.obj");
        flowerObj = new ImportedModel("shaderScene/flowers.obj");

        numTowerVertices  = towerObj.getNumVertices();
        numStarVertices   = starObj.getNumVertices();
        numCloudVertices  = cloudObj.getNumVertices();
        numSphereVertices = sphereObj.getNumVertices();
        numRainDropVertices = rainDropObj.getNumVertices();
        numFlowerVertices = flowerObj.getNumVertices();
        flowerMinY = findModelMinY(flowerObj);
        System.out.println("flowerMinY = " + flowerMinY);

        renderingProgram1 = Utils.createShaderProgram("shaderScene/vertShader1.glsl", "shaderScene/fragShader1.glsl");
        renderingProgram2 = Utils.createShaderProgram("shaderScene/vertShader2.glsl", "shaderScene/fragShader2.glsl");
		renderingProgram2Geo = Utils.createShaderProgram("shaderScene/vertShader2.glsl", "shaderScene/geoShader.glsl", "shaderScene/fragShader2.glsl");
        renderingProgram2Tess = Utils.createShaderProgram("shaderScene/vertShader2.glsl", "shaderScene/tessCShader.glsl", "shaderScene/tessEShader.glsl", "shaderScene/fragShader2.glsl");
        renderingProgramCubeMap = Utils.createShaderProgram("shaderScene/vertCShader.glsl", "shaderScene/fragCShader.glsl");

        gl.glGenVertexArrays(vao.length, vao, 0);
        gl.glBindVertexArray(vao[0]);
        setupVertices();
        setupRainSystem();

        cameraX = 0.0f;
        cameraY = 2.0f;
        cameraZ = 10.0f;
        startTime = System.currentTimeMillis();

        groundTextureDay = Utils.loadTexture("shaderScene/textures/Ground.jpg");
        finishTextureSetup(gl, groundTextureDay, true);
        groundTextureStorm = Utils.loadTexture("shaderScene/textures/mud.jpg");
        finishTextureSetup(gl, groundTextureStorm, true);
        towerTexture = Utils.loadTexture("shaderScene/textures/brick.png");
        finishTextureSetup(gl, towerTexture, false);
        towerNormalMap = Utils.loadTexture("shaderScene/normalMap/brick.jpg");
        finishTextureSetup(gl, towerNormalMap, false);
        starTexture = Utils.loadTexture("shaderScene/textures/gold.jpg");
        finishTextureSetup(gl, starTexture, false);
        cloudTexture = Utils.loadTexture("shaderScene/textures/cloud.jpg");
        finishTextureSetup(gl, cloudTexture, false);
        skyboxTexture = Utils.loadCubeMap("shaderScene/cubeMap");
        gl.glEnable(GL_TEXTURE_CUBE_MAP_SEAMLESS);
        gl.glEnable(GL_DEPTH_TEST);

        loadTerrainHeightImage("shaderScene/textures/groundHeight.jpg");
        terrainHeightMap = Utils.loadTexture("shaderScene/textures/groundHeight.jpg");
        finishTextureSetup(gl, terrainHeightMap, false);
        flowerTexture = Utils.loadTexture("shaderScene/textures/flowers.jpg");
        finishTextureSetup(gl, flowerTexture, false);

        setupShadowBuffers();

        biasMat.set(
            0.5f, 0.0f, 0.0f, 0.0f,
            0.0f, 0.5f, 0.0f, 0.0f,
            0.0f, 0.0f, 0.5f, 0.0f,
            0.5f, 0.5f, 0.5f, 1.0f
        );
    }

    private float findModelMinY(ImportedModel model)
    {
        float minY = Float.MAX_VALUE;
        Vector3f[] verts = model.getVertices();
        for (int i = 0; i < verts.length; i++)
        {
            if (verts[i].y < minY) minY = verts[i].y;
        }
        return minY;
    }

    private void finishTextureSetup(GL4 gl, int tex, boolean repeat)
    {
        gl.glBindTexture(GL_TEXTURE_2D, tex);
        if (repeat)
        {
            gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_REPEAT);
            gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_REPEAT);
        }
        gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR_MIPMAP_LINEAR);
        gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        gl.glGenerateMipmap(GL_TEXTURE_2D);
        if (gl.isExtensionAvailable("GL_EXT_texture_filter_anisotropic"))
        {
            float[] maxAniso = new float[1];
            gl.glGetFloatv(GL_MAX_TEXTURE_MAX_ANISOTROPY_EXT, maxAniso, 0);
            gl.glTexParameterf(GL_TEXTURE_2D, GL_TEXTURE_MAX_ANISOTROPY_EXT, maxAniso[0]);
        }
    }

	private void loadTerrainHeightImage(String filename)
	{
		try
		{
			Image img = new ImageIcon(filename).getImage();

			int w = img.getWidth(null);
			int h = img.getHeight(null);

			if (w <= 0 || h <= 0)
			{
				throw new RuntimeException("Could not load image size");
			}

			BufferedImage converted = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
			java.awt.Graphics2D g = converted.createGraphics();
			g.drawImage(img, 0, 0, null);
			g.dispose();

			terrainHeightImage = converted;
			terrainHeightImageWidth = w;
			terrainHeightImageHeight = h;
		}
		catch (Exception e)
		{
			terrainHeightImage = null;
			terrainHeightImageWidth = 0;
			terrainHeightImageHeight = 0;
			System.err.println("Could not read terrain height image for flower placement: " + filename);
			e.printStackTrace();
		}
	}

    private float getHeightMapValue(int x, int y)
    {
        if (terrainHeightImage == null) return 0.5f;

        x = Math.max(0, Math.min(terrainHeightImageWidth - 1, x));
        y = Math.max(0, Math.min(terrainHeightImageHeight - 1, y));

        int rgb = terrainHeightImage.getRGB(x, y);
        float r = (float)((rgb >> 16) & 0xFF) / 255.0f;
        float g = (float)((rgb >> 8) & 0xFF) / 255.0f;
        float b = (float)(rgb & 0xFF) / 255.0f;
        return (r + g + b) / 3.0f;
    }

    private float sampleTerrainY(float worldX, float worldZ)
    {
        if (terrainHeightImage == null || terrainHeightImageWidth <= 0 || terrainHeightImageHeight <= 0)
            return groundLocY;

        float u = clamp((worldX / terrainSize) + 0.5f, 0.0f, 1.0f);
        float v = clamp(0.5f - (worldZ / terrainSize), 0.0f, 1.0f);

        float imageX = u * (terrainHeightImageWidth - 1);
        float imageY = v * (terrainHeightImageHeight - 1);

        int x0 = (int)Math.floor(imageX);
        int y0 = (int)Math.floor(imageY);
        int x1 = Math.min(x0 + 1, terrainHeightImageWidth - 1);
        int y1 = Math.min(y0 + 1, terrainHeightImageHeight - 1);

        float tx = imageX - x0;
        float ty = imageY - y0;

        float h00 = getHeightMapValue(x0, y0);
        float h10 = getHeightMapValue(x1, y0);
        float h01 = getHeightMapValue(x0, y1);
        float h11 = getHeightMapValue(x1, y1);

        float h0 = h00 + (h10 - h00) * tx;
        float h1 = h01 + (h11 - h01) * tx;
        float height01 = h0 + (h1 - h0) * ty;

        return groundLocY + (height01 - 0.5f) * terrainHeightScale;
    }

    private float getFlowerY(int i, float scale)
    {
        return sampleTerrainY(flowerPositions[i][0], flowerPositions[i][1])
             - (flowerMinY * scale)
             + FLOWER_GROUND_OFFSET;
    }

    private void setupShadowBuffers()
    {
        GL4 gl = (GL4) GLContext.getCurrentGL();
        scSizeX = myCanvas.getWidth();
        scSizeY = myCanvas.getHeight();

        gl.glGenFramebuffers(1, shadowBuffer, 0);
        gl.glGenTextures(1, shadowTex, 0);
        gl.glBindTexture(GL_TEXTURE_2D, shadowTex[0]);
        gl.glTexImage2D(GL_TEXTURE_2D, 0, GL_DEPTH_COMPONENT32,
                        scSizeX, scSizeY, 0, GL_DEPTH_COMPONENT, GL_FLOAT, null);

        gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_LINEAR);
        gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_LINEAR);
        gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_MODE, GL_COMPARE_REF_TO_TEXTURE);
        gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_COMPARE_FUNC, GL_LEQUAL);
        gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_BORDER);
        gl.glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_BORDER);
        float[] borderColor = { 1.0f, 1.0f, 1.0f, 1.0f };
        gl.glTexParameterfv(GL_TEXTURE_2D, GL_TEXTURE_BORDER_COLOR, borderColor, 0);
    }

    private void sendShadowMVP(GL4 gl)
    {
        shadowMVP1.identity().mul(lightPmat).mul(lightVmat).mul(mMat);
        gl.glUniformMatrix4fv(lightMVPLoc, 1, false, shadowMVP1.get(vals));
    }

    private void sendPassTwoMatrices(GL4 gl)
    {
        mMat.invert(invTrMat);
        invTrMat.transpose(invTrMat);

        shadowMVP2.identity().mul(biasMat).mul(lightPmat).mul(lightVmat).mul(mMat);

        gl.glUniformMatrix4fv(mLoc, 1, false, mMat.get(vals));
        gl.glUniformMatrix4fv(vLoc, 1, false, vMat.get(vals));
        gl.glUniformMatrix4fv(pLoc, 1, false, pMat.get(vals));
        gl.glUniformMatrix4fv(nLoc, 1, false, invTrMat.get(vals));
        gl.glUniformMatrix4fv(sLoc, 1, false, shadowMVP2.get(vals));
    }

    private void fetchPassTwoUniforms(GL4 gl)
    {
        mLoc = gl.glGetUniformLocation(renderingProgram2, "m_matrix");
        vLoc = gl.glGetUniformLocation(renderingProgram2, "v_matrix");
        pLoc = gl.glGetUniformLocation(renderingProgram2, "p_matrix");
        nLoc = gl.glGetUniformLocation(renderingProgram2, "norm_matrix");
        sLoc = gl.glGetUniformLocation(renderingProgram2, "shadowMVP");
        useVertexColorLoc = gl.glGetUniformLocation(renderingProgram2, "useVertexColor");
        lightingEnabledLoc = gl.glGetUniformLocation(renderingProgram2, "lightingEnabled");
        globalAmbientLoc = gl.glGetUniformLocation(renderingProgram2, "globalAmbient");
        lightPosLoc = gl.glGetUniformLocation(renderingProgram2, "lightPos");
        lightAmbientLoc = gl.glGetUniformLocation(renderingProgram2, "lightAmbient");
        lightDiffuseLoc = gl.glGetUniformLocation(renderingProgram2, "lightDiffuse");
        lightSpecularLoc = gl.glGetUniformLocation(renderingProgram2, "lightSpecular");
        matAmbientLoc = gl.glGetUniformLocation(renderingProgram2, "matAmbient");
        matDiffuseLoc = gl.glGetUniformLocation(renderingProgram2, "matDiffuse");
        matSpecularLoc = gl.glGetUniformLocation(renderingProgram2, "matSpecular");
        matShininessLoc = gl.glGetUniformLocation(renderingProgram2, "matShininess");
    }

    private void bindCommonGeometry(GL4 gl, int posIndex, int texIndex, int normIndex)
    {
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[posIndex]);
        gl.glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(0);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[texIndex]);
        gl.glVertexAttribPointer(1, 2, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(1);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[normIndex]);
        gl.glVertexAttribPointer(3, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(3);
    }

    private void bindTowerWithNormalMap(GL4 gl)
    {
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[3]);
        gl.glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(0);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[4]);
        gl.glVertexAttribPointer(1, 2, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(1);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[18]);
        gl.glVertexAttribPointer(2, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(2);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[5]);
        gl.glVertexAttribPointer(3, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(3);
    }

    private void setupRainSystem()
    {
        for (int c = 0; c < CLOUD_COUNT; c++)
        {
            for (int d = 0; d < DROPS_PER_CLOUD; d++)
            {
                float x = -0.6f + (float)Math.random() * 1.2f;
                float y = -0.15f - (float)Math.random() * 0.15f;
                float z = -0.45f + (float)Math.random() * 0.9f;
                rainOffsets[c][d] = new Vector3f(x, y, z);
                rainStartOffsets[c][d] = 0.5f + (d / DROPS_PER_BURST);
            }
        }
    }

    private Vector3f getCloudWorldPosition(CycleState cycle, int i)
    {
        float x = cloudOffsets[i][0] + (float)Math.sin(cycle.t * 0.45f + i) * 1.5f;
        float y = cloudOffsets[i][1] + (float)Math.cos(cycle.t * 0.35f + i) * 0.2f;
        float z = cloudOffsets[i][2] + (float)Math.cos(cycle.t * 0.30f + i * 1.7f) * 0.7f;
        return new Vector3f(x, y, z);
    }

    private void drawRain(GL4 gl, CycleState cycle)
    {
        if (!cycle.cloudsVisible) return;

        int useNormalMapLoc = gl.glGetUniformLocation(renderingProgram2, "useNormalMap");
        int useEnvMapLoc = gl.glGetUniformLocation(renderingProgram2, "useEnvMap");
        int skyboxLoc = gl.glGetUniformLocation(renderingProgram2, "skybox");

        gl.glUniform1i(useVertexColorLoc, 0);
        gl.glUniform1i(useNormalMapLoc, 0);
        gl.glUniform1i(useEnvMapLoc, 1);
        gl.glUniform1i(skyboxLoc, 3);

        gl.glActiveTexture(GL_TEXTURE3);
        gl.glBindTexture(GL_TEXTURE_CUBE_MAP, skyboxTexture);

        float[] rainMatAmbient  = {0.10f, 0.10f, 0.10f};
        float[] rainMatDiffuse  = {0.55f, 0.55f, 0.65f};
        float[] rainMatSpecular = {0.80f, 0.80f, 0.90f};
        float rainMatShininess = 32.0f;

        gl.glUniform3fv(matAmbientLoc, 1, rainMatAmbient, 0);
        gl.glUniform3fv(matDiffuseLoc, 1, rainMatDiffuse, 0);
        gl.glUniform3fv(matSpecularLoc, 1, rainMatSpecular, 0);
        gl.glUniform1f(matShininessLoc, rainMatShininess);

        bindCommonGeometry(gl, 19, 20, 21);

        final float cloudAppearDelay = 2.0f;
        final float fallDuration = 1.0f;
        final float shrinkDuration = 0.18f;
        final float cycleDuration = fallDuration + shrinkDuration;
        final float waitingScale = 0.0015f;
        final float fullScale = 0.018f;
        final float growthCutoff = 0.15f;
        final float groundY = groundLocY - 1.0f;

        for (int c = 0; c < CLOUD_COUNT; c++)
        {
            Vector3f cloudPos = getCloudWorldPosition(cycle, c);
            for (int d = 0; d < DROPS_PER_CLOUD; d++)
            {
                Vector3f localOffset = rainOffsets[c][d];
                float spawnX = cloudPos.x + localOffset.x;
                float spawnY = cloudPos.y + localOffset.y;
                float spawnZ = cloudPos.z + localOffset.z;
                float localRainStart = cloudAppearDelay + rainStartOffsets[c][d];
                float localTime = cycle.t - localRainStart;

                if (localTime < 0.0f)
                {
                    drawRainDrop(gl, spawnX, spawnY, spawnZ, waitingScale);
                    continue;
                }

                float phase = localTime % cycleDuration;
                if (phase < fallDuration)
                {
                    float p = phase / fallDuration;
                    float scale = (p < growthCutoff) ? waitingScale + (fullScale - waitingScale) * (p / growthCutoff) : fullScale;
                    float spread = 1.0f + 0.1f * p;
                    float x = cloudPos.x + localOffset.x * spread;
                    float y = spawnY + (groundY - spawnY) * p;
                    float z = cloudPos.z + localOffset.z * spread;
                    drawRainDrop(gl, x, y, z, scale);
                }
                else
                {
                    float p = (phase - fallDuration) / shrinkDuration;
                    float spread = 1.25f;
                    float x = cloudPos.x + localOffset.x * spread;
                    float z = cloudPos.z + localOffset.z * spread;
                    float scale = Math.max(fullScale * (1.0f - p), waitingScale);
                    drawRainDrop(gl, x, groundY, z, scale);
                }
            }
        }

        gl.glUniform1i(useEnvMapLoc, 0);
    }

    private void drawRainDrop(GL4 gl, float x, float y, float z, float scale)
    {
        mMat.identity().translate(x, y, z).scale(scale);
        sendPassTwoMatrices(gl);
        gl.glDrawArrays(GL_TRIANGLES, 0, numRainDropVertices);
    }

    private void setSharedLightingUniforms(GL4 gl)
    {
        gl.glUniform1i(useVertexColorLoc, 0);
        gl.glUniform1i(lightingEnabledLoc, lightOn ? 1 : 0);
        gl.glUniform3fv(globalAmbientLoc, 1, globalAmbient, 0);

        Vector4f lightP = new Vector4f(lightX, lightY, lightZ, 1.0f);
        lightP.mul(vMat);
        float[] currLightPos = { lightP.x(), lightP.y(), lightP.z() };
        gl.glUniform3fv(lightPosLoc, 1, currLightPos, 0);
        gl.glUniform3fv(lightAmbientLoc, 1, lightAmbient, 0);
        gl.glUniform3fv(lightDiffuseLoc, 1, lightDiffuse, 0);
        gl.glUniform3fv(lightSpecularLoc, 1, lightSpecular, 0);

        int isTerrainLoc = gl.glGetUniformLocation(renderingProgram2, "isTerrain");
        int terrainPatchesPerSideLoc = gl.glGetUniformLocation(renderingProgram2, "terrainPatchesPerSide");
        gl.glUniform1i(isTerrainLoc, 0);
        gl.glUniform1i(terrainPatchesPerSideLoc, terrainPatchesPerSide);
    }

    private void passOne(CycleState cycle)
    {
        GL4 gl = (GL4) GLContext.getCurrentGL();
        gl.glUseProgram(renderingProgram1);
        lightMVPLoc = gl.glGetUniformLocation(renderingProgram1, "shadowMVP");

		// tower
        mMat.identity().translate(towerLocX, towerLocY, towerLocZ).scale(1.0f / 3.0f);
        sendShadowMVP(gl);
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[3]);
        gl.glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(0);
        gl.glDrawArrays(GL_TRIANGLES, 0, numTowerVertices);
		
		// clouds
        for (int i = 0; i < cloudOffsets.length; i++)
        {
            float x = cloudOffsets[i][0] + (float)Math.sin(cycle.t * 0.45f + i) * 1.5f;
            float y = cloudOffsets[i][1] + (float)Math.cos(cycle.t * 0.35f + i) * 0.2f;
            float z = cloudOffsets[i][2] + (float)Math.cos(cycle.t * 0.30f + i * 1.7f) * 0.7f;
            float rotY = cycle.t * 0.4f + i * 0.6f;
            mMat.identity().translate(x, y, z).rotateY(rotY).scale(cycle.cloudScale);
            sendShadowMVP(gl);
            gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[9]);
            gl.glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
            gl.glEnableVertexAttribArray(0);
            gl.glDrawArrays(GL_TRIANGLES, 0, numCloudVertices);
        }

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[flowerVboIndex]);
        gl.glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(0);

		// flowers
        for (int i = 0; i < FLOWER_COUNT; i++)
        {
            float flowerY = getFlowerY(i, cycle.flowerScale);

            mMat.identity()
                .translate(flowerPositions[i][0], flowerY, flowerPositions[i][1])
                .rotateY(flowerPositions[i][2])
                .scale(cycle.flowerScale);

            sendShadowMVP(gl);
            gl.glDrawArrays(GL_TRIANGLES, 0, numFlowerVertices);
        }
    }

    private void drawColoredSpherePassTwo(GL4 gl, Vector3f pos, float scale, float r, float g, float b)
    {
        float[] colors = new float[numSphereVertices * 3];
        for (int i = 0; i < numSphereVertices; i++)
        {
            colors[i * 3] = r;
            colors[i * 3 + 1] = g;
            colors[i * 3 + 2] = b;
        }

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[13]);
        FloatBuffer colBuf = Buffers.newDirectFloatBuffer(colors);
        gl.glBufferData(GL_ARRAY_BUFFER, colBuf.limit() * 4, colBuf, GL_DYNAMIC_DRAW);

        mMat.identity().translate(pos.x, pos.y, pos.z).scale(scale);
        sendPassTwoMatrices(gl);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[12]);
        gl.glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(0);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[13]);
        gl.glVertexAttribPointer(2, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(2);

        gl.glDrawArrays(GL_TRIANGLES, 0, numSphereVertices);
    }

    private void drawTerrain(GL4 gl, CycleState cycle)
    {
        gl.glUseProgram(renderingProgram2Tess);

        int tmLoc = gl.glGetUniformLocation(renderingProgram2Tess, "m_matrix");
        int tvLoc = gl.glGetUniformLocation(renderingProgram2Tess, "v_matrix");
        int tpLoc = gl.glGetUniformLocation(renderingProgram2Tess, "p_matrix");
        int tnLoc = gl.glGetUniformLocation(renderingProgram2Tess, "norm_matrix");
        int tsLoc = gl.glGetUniformLocation(renderingProgram2Tess, "shadowMVP");
        int tUseVertexColorLoc = gl.glGetUniformLocation(renderingProgram2Tess, "useVertexColor");
        int tLightingEnabledLoc = gl.glGetUniformLocation(renderingProgram2Tess, "lightingEnabled");
        int tUseNormalMapLoc = gl.glGetUniformLocation(renderingProgram2Tess, "useNormalMap");
        int tUseEnvMapLoc = gl.glGetUniformLocation(renderingProgram2Tess, "useEnvMap");
        int tGlobalAmbientLoc = gl.glGetUniformLocation(renderingProgram2Tess, "globalAmbient");
        int tLightPosLoc = gl.glGetUniformLocation(renderingProgram2Tess, "lightPos");
        int tLightAmbientLoc = gl.glGetUniformLocation(renderingProgram2Tess, "lightAmbient");
        int tLightDiffuseLoc = gl.glGetUniformLocation(renderingProgram2Tess, "lightDiffuse");
        int tLightSpecularLoc = gl.glGetUniformLocation(renderingProgram2Tess, "lightSpecular");
        int tMatAmbientLoc = gl.glGetUniformLocation(renderingProgram2Tess, "matAmbient");
        int tMatDiffuseLoc = gl.glGetUniformLocation(renderingProgram2Tess, "matDiffuse");
        int tMatSpecularLoc = gl.glGetUniformLocation(renderingProgram2Tess, "matSpecular");
        int tMatShininessLoc = gl.glGetUniformLocation(renderingProgram2Tess, "matShininess");
        int tIsTerrainLoc = gl.glGetUniformLocation(renderingProgram2Tess, "isTerrain");
        int tTerrainPatchesPerSideLoc = gl.glGetUniformLocation(renderingProgram2Tess, "terrainPatchesPerSide");
        int tTessOuterLoc = gl.glGetUniformLocation(renderingProgram2Tess, "terrainTessOuter");
        int tTessInnerLoc = gl.glGetUniformLocation(renderingProgram2Tess, "terrainTessInner");
        int tTerrainSizeLoc = gl.glGetUniformLocation(renderingProgram2Tess, "terrainSize");
        int tHeightScaleLoc = gl.glGetUniformLocation(renderingProgram2Tess, "terrainHeightScale");
        int tColorTexLoc = gl.glGetUniformLocation(renderingProgram2Tess, "samp");
        int tShadowTexLoc = gl.glGetUniformLocation(renderingProgram2Tess, "shadowTex");
        int tAlphaLoc = gl.glGetUniformLocation(renderingProgram2Tess, "alpha");

        gl.glUniform1i(tColorTexLoc, 0);
        gl.glUniform1i(tShadowTexLoc, 1);
        gl.glUniform1f(tAlphaLoc, 1.0f);
        setFogUniforms(gl, renderingProgram2Tess, cycle);
        gl.glUniform1i(tUseVertexColorLoc, 0);
        gl.glUniform1i(tLightingEnabledLoc, lightOn ? 1 : 0);
        gl.glUniform1i(tUseNormalMapLoc, 0);
        gl.glUniform1i(tUseEnvMapLoc, 0);
        gl.glUniform1i(tIsTerrainLoc, 1);
        gl.glUniform1i(tTerrainPatchesPerSideLoc, terrainPatchesPerSide);
        gl.glUniform1f(tTessOuterLoc, terrainTessOuter);
        gl.glUniform1f(tTessInnerLoc, terrainTessInner);
        gl.glUniform1f(tTerrainSizeLoc, terrainSize);
        gl.glUniform1f(tHeightScaleLoc, terrainHeightScale);

        gl.glUniform3fv(tGlobalAmbientLoc, 1, globalAmbient, 0);
        Vector4f tLightP = new Vector4f(lightX, lightY, lightZ, 1.0f);
        tLightP.mul(vMat);
        float[] terrainLightPos = { tLightP.x(), tLightP.y(), tLightP.z() };
        gl.glUniform3fv(tLightPosLoc, 1, terrainLightPos, 0);
        gl.glUniform3fv(tLightAmbientLoc, 1, lightAmbient, 0);
        gl.glUniform3fv(tLightDiffuseLoc, 1, lightDiffuse, 0);
        gl.glUniform3fv(tLightSpecularLoc, 1, lightSpecular, 0);

        gl.glUniform3fv(tMatAmbientLoc, 1, groundMatAmbient, 0);
        gl.glUniform3fv(tMatDiffuseLoc, 1, groundMatDiffuse, 0);
        gl.glUniform3fv(tMatSpecularLoc, 1, groundMatSpecular, 0);
        gl.glUniform1f(tMatShininessLoc, groundMatShininess);

        mMat.identity().translate(groundLocX, groundLocY, groundLocZ);
        mMat.invert(invTrMat);
        invTrMat.transpose(invTrMat);

        shadowMVP2.identity().mul(biasMat).mul(lightPmat).mul(lightVmat).mul(mMat);
        gl.glUniformMatrix4fv(tmLoc, 1, false, mMat.get(vals));
        gl.glUniformMatrix4fv(tvLoc, 1, false, vMat.get(vals));
        gl.glUniformMatrix4fv(tpLoc, 1, false, pMat.get(vals));
        gl.glUniformMatrix4fv(tnLoc, 1, false, invTrMat.get(vals));
        gl.glUniformMatrix4fv(tsLoc, 1, false, shadowMVP2.get(vals));

        gl.glActiveTexture(GL_TEXTURE0);
        gl.glBindTexture(GL_TEXTURE_2D, cycle.useStormGround ? groundTextureStorm : groundTextureDay);
        gl.glActiveTexture(GL_TEXTURE1);
        gl.glBindTexture(GL_TEXTURE_2D, shadowTex[0]);
        gl.glActiveTexture(GL_TEXTURE4);
        gl.glBindTexture(GL_TEXTURE_2D, terrainHeightMap);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[terrainPatchVboIndex]);
        gl.glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(0);
        gl.glDisable(GL_CULL_FACE);
        gl.glPatchParameteri(GL_PATCH_VERTICES, 4);
        gl.glPolygonMode(GL_FRONT_AND_BACK, GL_FILL);
        gl.glDrawArraysInstanced(GL_PATCHES, 0, 4, terrainPatchesPerSide * terrainPatchesPerSide);
        gl.glEnable(GL_CULL_FACE);
    }

    private void setFogUniforms(GL4 gl, int program, CycleState cycle)
    {
		int fogEnabledLoc = gl.glGetUniformLocation(program, "fogEnabled");
		int fogColorLoc = gl.glGetUniformLocation(program, "fogColor");
		int fogStartLoc = gl.glGetUniformLocation(program, "fogStart");
		int fogEndLoc = gl.glGetUniformLocation(program, "fogEnd");

		gl.glUniform1i(fogEnabledLoc, cycle.fogVisible ? 1 : 0);
		gl.glUniform3f(fogColorLoc, 0.45f, 0.55f, 0.65f);
		gl.glUniform1f(fogStartLoc, 3.0f);
		gl.glUniform1f(fogEndLoc, 13.0f);
    }

    private void drawFlowers(GL4 gl, CycleState cycle)
    {
        if (cycle.flowerScale <= 0.0005f) return;

        gl.glUniform1i(useVertexColorLoc, 0);
        gl.glUniform3fv(matAmbientLoc, 1, flowerMatAmbient, 0);
        gl.glUniform3fv(matDiffuseLoc, 1, flowerMatDiffuse, 0);
        gl.glUniform3fv(matSpecularLoc, 1, flowerMatSpecular, 0);
        gl.glUniform1f(matShininessLoc, flowerMatShininess);

        bindCommonGeometry(gl, flowerVboIndex, flowerVboIndex + 1, flowerVboIndex + 2);
        gl.glActiveTexture(GL_TEXTURE0);
        gl.glBindTexture(GL_TEXTURE_2D, flowerTexture);

        for (int i = 0; i < FLOWER_COUNT; i++)
        {
            float flowerY = getFlowerY(i, cycle.flowerScale);

            mMat.identity()
                .translate(flowerPositions[i][0], flowerY, flowerPositions[i][1])
                .rotateY(flowerPositions[i][2])
                .scale(cycle.flowerScale);

            sendPassTwoMatrices(gl);
            gl.glDrawArrays(GL_TRIANGLES, 0, numFlowerVertices);
        }
    }

    private void drawWaterPlane(GL4 gl, CycleState cycle)
    {
        if (cycle.waterLevel <= 0.001f) return;

        int useNormalMapLoc = gl.glGetUniformLocation(renderingProgram2, "useNormalMap");
        int useEnvMapLoc = gl.glGetUniformLocation(renderingProgram2, "useEnvMap");
        int skyboxLoc = gl.glGetUniformLocation(renderingProgram2, "skybox");

        gl.glUniform1i(useVertexColorLoc, 0);
        gl.glUniform1i(useNormalMapLoc, 0);
        gl.glUniform1i(useEnvMapLoc, 1);
        gl.glUniform1i(skyboxLoc, 3);
        gl.glActiveTexture(GL_TEXTURE3);
        gl.glBindTexture(GL_TEXTURE_CUBE_MAP, skyboxTexture);

        bindCommonGeometry(gl, waterPlaneVboIndex, waterPlaneVboIndex + 1, waterPlaneVboIndex + 2);
        mMat.identity().translate(groundLocX, groundLocY - 1.6f + cycle.waterLevel, groundLocZ);
        sendPassTwoMatrices(gl);

        gl.glDisable(GL_CULL_FACE);
        gl.glDrawArrays(GL_TRIANGLES, 0, 6);
        gl.glEnable(GL_CULL_FACE);
        gl.glUniform1i(useEnvMapLoc, 0);
    }

    private void passTwo(CycleState cycle)
    {
        GL4 gl = (GL4) GLContext.getCurrentGL();
        gl.glUseProgram(renderingProgram2);
        fetchPassTwoUniforms(gl);
		gl.glUniform1f(gl.glGetUniformLocation(renderingProgram2, "alpha"), 1.0f);

        int colorTexLoc = gl.glGetUniformLocation(renderingProgram2, "samp");
        int shadowTexLoc = gl.glGetUniformLocation(renderingProgram2, "shadowTex");
        int normalMapLoc = gl.glGetUniformLocation(renderingProgram2, "normalMap");
        int useNormalMapLoc = gl.glGetUniformLocation(renderingProgram2, "useNormalMap");
        int texTileLoc = gl.glGetUniformLocation(renderingProgram2, "texTile");
        gl.glUniform1i(colorTexLoc, 0);
        gl.glUniform1i(shadowTexLoc, 1);
        gl.glUniform1i(normalMapLoc, 2);
        gl.glUniform1f(texTileLoc, 1.0f);
		
		setFogUniforms(gl, renderingProgram2, cycle);

        setSharedLightingUniforms(gl);
        gl.glEnable(GL_CULL_FACE);
        gl.glFrontFace(GL_CCW);
        gl.glEnable(GL_DEPTH_TEST);
        gl.glDepthFunc(GL_LEQUAL);

        drawTerrain(gl, cycle);

        gl.glUseProgram(renderingProgram2);
        fetchPassTwoUniforms(gl);
        setSharedLightingUniforms(gl);

        gl.glUniform3fv(matAmbientLoc, 1, towerMatAmbient, 0);
        gl.glUniform3fv(matDiffuseLoc, 1, towerMatDiffuse, 0);
        gl.glUniform3fv(matSpecularLoc, 1, towerMatSpecular, 0);
        gl.glUniform1f(matShininessLoc, towerMatShininess);
        gl.glUniform1i(useNormalMapLoc, 1);
        gl.glUniform1f(texTileLoc, 6.0f);
        bindTowerWithNormalMap(gl);
        mMat.identity().translate(towerLocX, towerLocY, towerLocZ).scale(1.0f / 3.0f);
        sendPassTwoMatrices(gl);
        gl.glActiveTexture(GL_TEXTURE0);
        gl.glBindTexture(GL_TEXTURE_2D, towerTexture);
        gl.glActiveTexture(GL_TEXTURE2);
        gl.glBindTexture(GL_TEXTURE_2D, towerNormalMap);
        gl.glDrawArrays(GL_TRIANGLES, 0, numTowerVertices);
        gl.glUniform1i(useNormalMapLoc, 0);
        gl.glUniform1f(texTileLoc, 1.0f);
		
		// transparent crystal above the tower
		gl.glEnable(GL_BLEND);
		gl.glBlendFunc(GL_SRC_ALPHA, GL_ONE_MINUS_SRC_ALPHA);
		gl.glDisable(GL_CULL_FACE);

		gl.glUniform3fv(matAmbientLoc, 1, new float[]{0.10f, 0.20f, 0.30f}, 0);
		gl.glUniform3fv(matDiffuseLoc, 1, new float[]{0.35f, 0.60f, 0.85f}, 0);
		gl.glUniform3fv(matSpecularLoc, 1, new float[]{1.0f, 1.0f, 1.0f}, 0);
		gl.glUniform1f(matShininessLoc, 80.0f);

		mMat.identity()
			.translate(0.0f, 3.0f, 0.0f)
			.rotateY(cycle.t)
			.scale(0.9f);

		sendPassTwoMatrices(gl);

		bindCommonGeometry(gl, crystalVboIndex, crystalVboIndex + 1, crystalVboIndex + 2);

		gl.glUniform1f(gl.glGetUniformLocation(renderingProgram2, "alpha"), 0.35f);
		gl.glDrawArrays(GL_TRIANGLES, 0, crystalVertexCount);

		gl.glUniform1f(gl.glGetUniformLocation(renderingProgram2, "alpha"), 1.0f);

		gl.glDisable(GL_BLEND);
		gl.glEnable(GL_CULL_FACE);

        drawFlowers(gl, cycle);
        drawWaterPlane(gl, cycle);

		if (cycle.starScale > 0.0005f)
		{
			gl.glUseProgram(renderingProgram2Geo);

			// fetch uniforms
			mLoc = gl.glGetUniformLocation(renderingProgram2Geo, "m_matrix");
			vLoc = gl.glGetUniformLocation(renderingProgram2Geo, "v_matrix");
			pLoc = gl.glGetUniformLocation(renderingProgram2Geo, "p_matrix");
			nLoc = gl.glGetUniformLocation(renderingProgram2Geo, "norm_matrix");
			sLoc = gl.glGetUniformLocation(renderingProgram2Geo, "shadowMVP");

			useVertexColorLoc = gl.glGetUniformLocation(renderingProgram2Geo, "useVertexColor");
			lightingEnabledLoc = gl.glGetUniformLocation(renderingProgram2Geo, "lightingEnabled");
			globalAmbientLoc = gl.glGetUniformLocation(renderingProgram2Geo, "globalAmbient");
			lightPosLoc = gl.glGetUniformLocation(renderingProgram2Geo, "lightPos");
			lightAmbientLoc = gl.glGetUniformLocation(renderingProgram2Geo, "lightAmbient");
			lightDiffuseLoc = gl.glGetUniformLocation(renderingProgram2Geo, "lightDiffuse");
			lightSpecularLoc = gl.glGetUniformLocation(renderingProgram2Geo, "lightSpecular");
			matAmbientLoc = gl.glGetUniformLocation(renderingProgram2Geo, "matAmbient");
			matDiffuseLoc = gl.glGetUniformLocation(renderingProgram2Geo, "matDiffuse");
			matSpecularLoc = gl.glGetUniformLocation(renderingProgram2Geo, "matSpecular");
			matShininessLoc = gl.glGetUniformLocation(renderingProgram2Geo, "matShininess");

			// texture + shadow
			gl.glUniform1i(gl.glGetUniformLocation(renderingProgram2Geo, "samp"), 0);
			gl.glUniform1i(gl.glGetUniformLocation(renderingProgram2Geo, "shadowTex"), 1);

			// lighting
			gl.glUniform1i(useVertexColorLoc, 0);
			gl.glUniform1i(lightingEnabledLoc, lightOn ? 1 : 0);
			gl.glUniform3fv(globalAmbientLoc, 1, globalAmbient, 0);

			Vector4f lightP = new Vector4f(lightX, lightY, lightZ, 1.0f);
			lightP.mul(vMat);
			float[] currLightPos = { lightP.x(), lightP.y(), lightP.z() };
			gl.glUniform3fv(lightPosLoc, 1, currLightPos, 0);
			gl.glUniform3fv(lightAmbientLoc, 1, lightAmbient, 0);
			gl.glUniform3fv(lightDiffuseLoc, 1, lightDiffuse, 0);
			gl.glUniform3fv(lightSpecularLoc, 1, lightSpecular, 0);

			// material
			gl.glUniform3fv(matAmbientLoc, 1, new float[]{0.35f, 0.28f, 0.08f}, 0);
			gl.glUniform3fv(matDiffuseLoc, 1, new float[]{1.0f, 0.78f, 0.18f}, 0);
			gl.glUniform3fv(matSpecularLoc, 1, new float[]{1.0f, 0.95f, 0.55f}, 0);
			gl.glUniform1f(matShininessLoc, 40.0f);

			// geo cycle
			gl.glUniform1f(gl.glGetUniformLocation(renderingProgram2Geo, "time"),cycle.t);

			bindCommonGeometry(gl, 6, 7, 8);

			gl.glActiveTexture(GL_TEXTURE0);
			gl.glBindTexture(GL_TEXTURE_2D, starTexture);

			for (int i = 0; i < starPositions.length; i++)
			{
				mMat.identity()
					.translate(starPositions[i][0], starPositions[i][1], starPositions[i][2])
					.scale(cycle.starScale);

				sendPassTwoMatrices(gl);
				gl.glDrawArrays(GL_TRIANGLES, 0, numStarVertices);
			}

			// switch BACK to original program
			gl.glUseProgram(renderingProgram2);
			fetchPassTwoUniforms(gl);
			setSharedLightingUniforms(gl);
		}

        gl.glUniform3fv(matAmbientLoc, 1, cloudMatAmbient, 0);
        gl.glUniform3fv(matDiffuseLoc, 1, cloudMatDiffuse, 0);
        gl.glUniform3fv(matSpecularLoc, 1, cloudMatSpecular, 0);
        gl.glUniform1f(matShininessLoc, cloudMatShininess);
        bindCommonGeometry(gl, 9, 10, 11);
        gl.glActiveTexture(GL_TEXTURE0);
        gl.glBindTexture(GL_TEXTURE_2D, cloudTexture);
        for (int i = 0; i < cloudOffsets.length; i++)
        {
            float x = cloudOffsets[i][0] + (float)Math.sin(cycle.t * 0.45f + i) * 1.5f;
            float y = cloudOffsets[i][1] + (float)Math.cos(cycle.t * 0.35f + i) * 0.2f;
            float z = cloudOffsets[i][2] + (float)Math.cos(cycle.t * 0.30f + i * 1.7f) * 0.7f;
            float rotY = cycle.t * 0.4f + i * 0.6f;
            mMat.identity().translate(x, y, z).rotateY(rotY).scale(cycle.cloudScale);
            sendPassTwoMatrices(gl);
            gl.glDrawArrays(GL_TRIANGLES, 0, numCloudVertices);
        }

        drawRain(gl, cycle);

        gl.glUniform1i(useVertexColorLoc, 1);
        drawColoredSpherePassTwo(gl, cycle.sunPos, 0.35f, 1.0f, 0.85f, 0.1f);
        drawColoredSpherePassTwo(gl, cycle.moonPos, 0.28f, 0.7f, 0.8f, 1.0f);

        if (showAxes)
        {
            mMat.identity();
            sendPassTwoMatrices(gl);
            gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[15]);
            gl.glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
            gl.glEnableVertexAttribArray(0);
            gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[16]);
            gl.glVertexAttribPointer(2, 3, GL_FLOAT, false, 0, 0);
            gl.glEnableVertexAttribArray(2);
            gl.glLineWidth(3.0f);
            gl.glDrawArrays(GL_LINES, 0, 6);
        }

        if (showLightMarker)
            drawColoredSpherePassTwo(gl, new Vector3f(lightX, lightY, lightZ), 0.12f, 1.0f, 1.0f, 0.0f);

        gl.glUniform1i(useVertexColorLoc, 0);
    }

    public void display(GLAutoDrawable drawable)
    {
        GL4 gl = (GL4) GLContext.getCurrentGL();
        gl.glBindVertexArray(vao[0]);
        gl.glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

        aspectSetup();
        buildViewMatrix();

        CycleState cycle = computeCycleState();
        if (followSunLight)
        {
            lightX = cycle.sunPos.x;
            lightY = cycle.sunPos.y;
            lightZ = cycle.sunPos.z;
        }

        Vector3f lightPos = new Vector3f(lightX, lightY, lightZ);
        Vector3f origin = new Vector3f(0.0f, 0.0f, 0.0f);
        Vector3f up = new Vector3f(0.0f, 1.0f, 0.0f);
        lightVmat.identity().setLookAt(lightPos, origin, up);
        lightPmat.identity().setPerspective((float)Math.toRadians(60.0f), (float)scSizeX / (float)scSizeY, 0.1f, 1000.0f);

        gl.glBindFramebuffer(GL_FRAMEBUFFER, shadowBuffer[0]);
        gl.glFramebufferTexture(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, shadowTex[0], 0);
        gl.glDrawBuffer(GL_NONE);
        gl.glEnable(GL_DEPTH_TEST);
        gl.glClear(GL_DEPTH_BUFFER_BIT);
        gl.glEnable(GL_POLYGON_OFFSET_FILL);
        gl.glPolygonOffset(3.0f, 5.0f);
        passOne(cycle);
        gl.glDisable(GL_POLYGON_OFFSET_FILL);
        gl.glBindFramebuffer(GL_FRAMEBUFFER, 0);

		gl.glClearColor(0.7f, 0.8f, 0.9f, 1.0f); // blue-grey fog background
		gl.glClear(GL_COLOR_BUFFER_BIT | GL_DEPTH_BUFFER_BIT);

		if (!cycle.fogVisible)
		{
			drawSkybox(gl);
		}

		gl.glActiveTexture(GL_TEXTURE1);
		gl.glBindTexture(GL_TEXTURE_2D, shadowTex[0]);
		passTwo(cycle);
    }

    private CycleState computeCycleState()
    {
        float t = (System.currentTimeMillis() - startTime) * 0.001f;
        float orbitAngle = (t / FULL_ROTATION_SECONDS) * ((float)Math.PI * 2.0f);

        Vector3f sunPos = new Vector3f(
            ORBIT_CENTER_X + (float)Math.cos(orbitAngle) * ORBIT_RADIUS,
            ORBIT_CENTER_Y + (float)Math.sin(orbitAngle) * ORBIT_RADIUS,
            ORBIT_CENTER_Z
        );
        Vector3f moonPos = new Vector3f(
            ORBIT_CENTER_X + (float)Math.cos(orbitAngle + Math.PI) * ORBIT_RADIUS,
            ORBIT_CENTER_Y + (float)Math.sin(orbitAngle + Math.PI) * ORBIT_RADIUS,
            ORBIT_CENTER_Z
        );

        boolean isDay = sunPos.y > groundLocY + 0.5f;
        float dayNightBlend = clamp((sunPos.y - groundLocY) / 8.0f, 0.0f, 1.0f);
        float starScale = 0.015f * (1.0f - dayNightBlend);
        int dayIndex = (int)(t / FULL_ROTATION_SECONDS);
        boolean cloudsActiveWindow = (dayIndex % 2) == 1;
        float dayTime = t % FULL_ROTATION_SECONDS;
        boolean cloudsVisible = cloudsActiveWindow && dayTime >= 2.0f;
        boolean useStormGround = cloudsActiveWindow && dayTime >= 4.0f;
        float cloudScale = cloudsVisible ? 0.6f : 0.001f;
		boolean fogVisible =(cloudsActiveWindow && dayTime >= FOG_START_IN_STORM_CYCLE)
							|| (!cloudsActiveWindow && dayIndex > 0 && dayTime < FOG_CLEAR_IN_CLEAR_CYCLE);

        float stormProgress = cloudsActiveWindow ? clamp((dayTime - 4.0f) / 3.0f, 0.0f, 1.0f) : 0.0f;
        float recoverProgress = cloudsActiveWindow ? 0.0f : clamp(dayTime / 3.0f, 0.0f, 1.0f);
        float flowerScale = FLOWER_FULL_SCALE;
        if (cloudsActiveWindow)
            flowerScale = FLOWER_FULL_SCALE + (FLOWER_WILT_SCALE - FLOWER_FULL_SCALE) * stormProgress;
        else
            flowerScale = FLOWER_WILT_SCALE + (FLOWER_FULL_SCALE - FLOWER_WILT_SCALE) * recoverProgress;
        float waterLevel = WATER_MAX_RISE * stormProgress;

        return new CycleState(sunPos, moonPos, isDay, starScale, cloudsVisible, cloudScale, useStormGround, fogVisible, flowerScale, waterLevel, t);
    }

    private void aspectSetup()
    {
        float aspect = (float) myCanvas.getWidth() / (float) myCanvas.getHeight();
        pMat.identity().setPerspective((float)Math.toRadians(60.0f), aspect, 0.1f, 1000.0f);
    }

    private void buildViewMatrix()
    {
        vMat.identity();
        vMat.set(
            u.x, v.x, n.x, 0.0f,
            u.y, v.y, n.y, 0.0f,
            u.z, v.z, n.z, 0.0f,
            0.0f, 0.0f, 0.0f, 1.0f
        );
        vMat.translate(-cameraX, -cameraY, -cameraZ);
    }

    private void setupVertices()
    {
        GL4 gl = (GL4) GLContext.getCurrentGL();

        float[] axisPositions = {
            0.0f, 0.0f, 0.0f,   3.0f, 0.0f, 0.0f,
            0.0f, 0.0f, 0.0f,   0.0f, 3.0f, 0.0f,
            0.0f, 0.0f, 0.0f,   0.0f, 0.0f, 3.0f
        };

        float[] axisColors = {
            1.0f, 0.0f, 0.0f,   1.0f, 0.0f, 0.0f,
            0.0f, 1.0f, 0.0f,   0.0f, 1.0f, 0.0f,
            0.0f, 0.0f, 1.0f,   0.0f, 0.0f, 1.0f
        };

        float[] terrainPatch = {
            0.0f, 0.0f, 0.0f,
            1.0f, 0.0f, 0.0f,
            0.0f, 0.0f, 1.0f,
            1.0f, 0.0f, 1.0f
        };

        float halfTerrain = terrainSize * 0.5f;
        float[] waterPositions = {
            -halfTerrain, 0.0f, -halfTerrain,   halfTerrain, 0.0f, -halfTerrain,   halfTerrain, 0.0f,  halfTerrain,
            -halfTerrain, 0.0f, -halfTerrain,   halfTerrain, 0.0f,  halfTerrain,  -halfTerrain, 0.0f,  halfTerrain
        };
        float[] waterTexCoords = {
            0.0f, 0.0f,   1.0f, 0.0f,   1.0f, 1.0f,
            0.0f, 0.0f,   1.0f, 1.0f,   0.0f, 1.0f
        };
        float[] waterNormals = {
            0.0f, 1.0f, 0.0f,   0.0f, 1.0f, 0.0f,   0.0f, 1.0f, 0.0f,
            0.0f, 1.0f, 0.0f,   0.0f, 1.0f, 0.0f,   0.0f, 1.0f, 0.0f
        };
		
		// crystal from A2
		float r = 0.5f;
		float h = 0.6f;

		float[] crystalPositions = {
			// top
			-r, 0.0f, -r,   r, 0.0f, -r,   0.0f,  h, 0.0f,
			 r, 0.0f, -r,   r, 0.0f,  r,   0.0f,  h, 0.0f,
			 r, 0.0f,  r,  -r, 0.0f,  r,   0.0f,  h, 0.0f,
			-r, 0.0f,  r,  -r, 0.0f, -r,   0.0f,  h, 0.0f,

			// bottom
			 r, 0.0f, -r,  -r, 0.0f, -r,   0.0f, -3.0f*h, 0.0f,
			 r, 0.0f,  r,   r, 0.0f, -r,   0.0f, -3.0f*h, 0.0f,
			-r, 0.0f,  r,   r, 0.0f,  r,   0.0f, -3.0f*h, 0.0f,
			-r, 0.0f, -r,  -r, 0.0f,  r,   0.0f, -3.0f*h, 0.0f
		};

		float[] crystalTexCoords = {
			0.0f,0.0f,  1.0f,0.0f,  0.5f,1.0f,
			0.0f,0.0f,  1.0f,0.0f,  0.5f,1.0f,
			0.0f,0.0f,  1.0f,0.0f,  0.5f,1.0f,
			0.0f,0.0f,  1.0f,0.0f,  0.5f,1.0f,

			0.0f,0.0f,  1.0f,0.0f,  0.5f,1.0f,
			0.0f,0.0f,  1.0f,0.0f,  0.5f,1.0f,
			0.0f,0.0f,  1.0f,0.0f,  0.5f,1.0f,
			0.0f,0.0f,  1.0f,0.0f,  0.5f,1.0f
		};

		float[] crystalNormals = new float[crystalPositions.length];
		for (int i = 0; i < crystalNormals.length / 3; i++)
		{
			crystalNormals[i*3] = 0.0f;
			crystalNormals[i*3 + 1] = 1.0f;
			crystalNormals[i*3 + 2] = 0.0f;
		}

        float[] skyboxCubePositions = {
            -1.0f,  1.0f, -1.0f,  -1.0f, -1.0f, -1.0f,   1.0f, -1.0f, -1.0f,
             1.0f, -1.0f, -1.0f,   1.0f,  1.0f, -1.0f,  -1.0f,  1.0f, -1.0f,
             1.0f, -1.0f, -1.0f,   1.0f, -1.0f,  1.0f,   1.0f,  1.0f, -1.0f,
             1.0f, -1.0f,  1.0f,   1.0f,  1.0f,  1.0f,   1.0f,  1.0f, -1.0f,
             1.0f, -1.0f,  1.0f,  -1.0f, -1.0f,  1.0f,   1.0f,  1.0f,  1.0f,
            -1.0f, -1.0f,  1.0f,  -1.0f,  1.0f,  1.0f,   1.0f,  1.0f,  1.0f,
            -1.0f, -1.0f,  1.0f,  -1.0f, -1.0f, -1.0f,  -1.0f,  1.0f,  1.0f,
            -1.0f, -1.0f, -1.0f,  -1.0f,  1.0f, -1.0f,  -1.0f,  1.0f,  1.0f,
            -1.0f, -1.0f,  1.0f,   1.0f, -1.0f,  1.0f,   1.0f, -1.0f, -1.0f,
             1.0f, -1.0f, -1.0f,  -1.0f, -1.0f, -1.0f,  -1.0f, -1.0f,  1.0f,
            -1.0f,  1.0f, -1.0f,   1.0f,  1.0f, -1.0f,   1.0f,  1.0f,  1.0f,
             1.0f,  1.0f,  1.0f,  -1.0f,  1.0f,  1.0f,  -1.0f,  1.0f, -1.0f
        };

        gl.glGenBuffers(vbo.length, vbo, 0);
        loadModelWithTangents(towerObj, 3, 18);
        loadModel(starObj, 6);
        loadModel(cloudObj, 9);
        loadModel(rainDropObj, 19);
        loadModel(flowerObj, flowerVboIndex);
        loadSphereModel(12);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[15]);
        FloatBuffer axisPosBuf = Buffers.newDirectFloatBuffer(axisPositions);
        gl.glBufferData(GL_ARRAY_BUFFER, axisPosBuf.limit() * 4, axisPosBuf, GL_STATIC_DRAW);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[16]);
        FloatBuffer axisColorBuf = Buffers.newDirectFloatBuffer(axisColors);
        gl.glBufferData(GL_ARRAY_BUFFER, axisColorBuf.limit() * 4, axisColorBuf, GL_STATIC_DRAW);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[17]);
        FloatBuffer skyboxBuf = Buffers.newDirectFloatBuffer(skyboxCubePositions);
        gl.glBufferData(GL_ARRAY_BUFFER, skyboxBuf.limit() * 4, skyboxBuf, GL_STATIC_DRAW);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[terrainPatchVboIndex]);
        FloatBuffer terrainPatchBuf = Buffers.newDirectFloatBuffer(terrainPatch);
        gl.glBufferData(GL_ARRAY_BUFFER, terrainPatchBuf.limit() * 4, terrainPatchBuf, GL_STATIC_DRAW);

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[waterPlaneVboIndex]);
        FloatBuffer waterPosBuf = Buffers.newDirectFloatBuffer(waterPositions);
        gl.glBufferData(GL_ARRAY_BUFFER, waterPosBuf.limit() * 4, waterPosBuf, GL_STATIC_DRAW);
		
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[waterPlaneVboIndex + 1]);
        FloatBuffer waterTexBuf = Buffers.newDirectFloatBuffer(waterTexCoords);
        gl.glBufferData(GL_ARRAY_BUFFER, waterTexBuf.limit() * 4, waterTexBuf, GL_STATIC_DRAW);
		
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[waterPlaneVboIndex + 2]);
        FloatBuffer waterNormBuf = Buffers.newDirectFloatBuffer(waterNormals);
        gl.glBufferData(GL_ARRAY_BUFFER, waterNormBuf.limit() * 4, waterNormBuf, GL_STATIC_DRAW);
		
		gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[crystalVboIndex]);
		FloatBuffer crystalPosBuf = Buffers.newDirectFloatBuffer(crystalPositions);
		gl.glBufferData(GL_ARRAY_BUFFER, crystalPosBuf.limit() * 4, crystalPosBuf, GL_STATIC_DRAW);

		gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[crystalVboIndex + 1]);
		FloatBuffer crystalTexBuf = Buffers.newDirectFloatBuffer(crystalTexCoords);
		gl.glBufferData(GL_ARRAY_BUFFER, crystalTexBuf.limit() * 4, crystalTexBuf, GL_STATIC_DRAW);

		gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[crystalVboIndex + 2]);
		FloatBuffer crystalNormBuf = Buffers.newDirectFloatBuffer(crystalNormals);
		gl.glBufferData(GL_ARRAY_BUFFER, crystalNormBuf.limit() * 4, crystalNormBuf, GL_STATIC_DRAW);
    }

    private void loadModel(ImportedModel model, int startIndex)
    {
        GL4 gl = (GL4) GLContext.getCurrentGL();
        int count = model.getNumVertices();
        Vector3f[] verts = model.getVertices();
        Vector2f[] tex = model.getTexCoords();
        Vector3f[] norms = model.getNormals();

        float[] pos = new float[count * 3];
        float[] tc = new float[count * 2];
        float[] nor = new float[count * 3];

        for (int i = 0; i < count; i++)
        {
            pos[i*3] = verts[i].x(); pos[i*3+1] = verts[i].y(); pos[i*3+2] = verts[i].z();
            tc[i*2] = tex[i].x(); tc[i*2+1] = tex[i].y();
            nor[i*3] = norms[i].x(); nor[i*3+1] = norms[i].y(); nor[i*3+2] = norms[i].z();
        }

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[startIndex]);
        FloatBuffer posBuf = Buffers.newDirectFloatBuffer(pos);
        gl.glBufferData(GL_ARRAY_BUFFER, posBuf.limit() * 4, posBuf, GL_STATIC_DRAW);
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[startIndex + 1]);
        FloatBuffer texBuf = Buffers.newDirectFloatBuffer(tc);
        gl.glBufferData(GL_ARRAY_BUFFER, texBuf.limit() * 4, texBuf, GL_STATIC_DRAW);
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[startIndex + 2]);
        FloatBuffer normBuf = Buffers.newDirectFloatBuffer(nor);
        gl.glBufferData(GL_ARRAY_BUFFER, normBuf.limit() * 4, normBuf, GL_STATIC_DRAW);
    }

    private void loadModelWithTangents(ImportedModel model, int startIndex, int tanIndex)
    {
        GL4 gl = (GL4) GLContext.getCurrentGL();
        int count = model.getNumVertices();
        Vector3f[] verts = model.getVertices();
        Vector2f[] tex = model.getTexCoords();
        Vector3f[] norms = model.getNormals();
        Vector3f[] tans = model.getTangents();

        float[] pos = new float[count * 3];
        float[] tc  = new float[count * 2];
        float[] nor = new float[count * 3];
        float[] tan = new float[count * 3];

        for (int i = 0; i < count; i++)
        {
            pos[i*3] = verts[i].x(); pos[i*3+1] = verts[i].y(); pos[i*3+2] = verts[i].z();
            tc[i*2]  = tex[i].x();   tc[i*2+1]  = tex[i].y();
            nor[i*3] = norms[i].x(); nor[i*3+1] = norms[i].y(); nor[i*3+2] = norms[i].z();
            tan[i*3] = tans[i].x();  tan[i*3+1] = tans[i].y();  tan[i*3+2] = tans[i].z();
        }

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[startIndex]);
        FloatBuffer posBuf = Buffers.newDirectFloatBuffer(pos);
        gl.glBufferData(GL_ARRAY_BUFFER, posBuf.limit() * 4, posBuf, GL_STATIC_DRAW);
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[startIndex + 1]);
        FloatBuffer texBuf = Buffers.newDirectFloatBuffer(tc);
        gl.glBufferData(GL_ARRAY_BUFFER, texBuf.limit() * 4, texBuf, GL_STATIC_DRAW);
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[startIndex + 2]);
        FloatBuffer normBuf = Buffers.newDirectFloatBuffer(nor);
        gl.glBufferData(GL_ARRAY_BUFFER, normBuf.limit() * 4, normBuf, GL_STATIC_DRAW);
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[tanIndex]);
        FloatBuffer tanBuf = Buffers.newDirectFloatBuffer(tan);
        gl.glBufferData(GL_ARRAY_BUFFER, tanBuf.limit() * 4, tanBuf, GL_STATIC_DRAW);
    }

    private void loadSphereModel(int startIndex)
    {
        GL4 gl = (GL4) GLContext.getCurrentGL();
        Vector3f[] verts = sphereObj.getVertices();
        float[] pos = new float[numSphereVertices * 3];
        float[] col = new float[numSphereVertices * 3];
        for (int i = 0; i < numSphereVertices; i++)
        {
            pos[i*3] = verts[i].x(); pos[i*3+1] = verts[i].y(); pos[i*3+2] = verts[i].z();
            col[i*3] = 1.0f; col[i*3+1] = 1.0f; col[i*3+2] = 0.0f;
        }
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[startIndex]);
        FloatBuffer posBuf = Buffers.newDirectFloatBuffer(pos);
        gl.glBufferData(GL_ARRAY_BUFFER, posBuf.limit() * 4, posBuf, GL_STATIC_DRAW);
        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[startIndex + 1]);
        FloatBuffer colBuf = Buffers.newDirectFloatBuffer(col);
        gl.glBufferData(GL_ARRAY_BUFFER, colBuf.limit() * 4, colBuf, GL_STATIC_DRAW);
    }

    private void drawSkybox(GL4 gl)
    {
        Matrix4f skyVMat = new Matrix4f();
        skyVMat.set(
            u.x, v.x, n.x, 0.0f,
            u.y, v.y, n.y, 0.0f,
            u.z, v.z, n.z, 0.0f,
            0.0f, 0.0f, 0.0f, 1.0f
        );

        gl.glUseProgram(renderingProgramCubeMap);
        int vLocCube = gl.glGetUniformLocation(renderingProgramCubeMap, "v_matrix");
        int pLocCube = gl.glGetUniformLocation(renderingProgramCubeMap, "p_matrix");
        gl.glUniformMatrix4fv(vLocCube, 1, false, skyVMat.get(vals));
        gl.glUniformMatrix4fv(pLocCube, 1, false, pMat.get(vals));

        gl.glBindBuffer(GL_ARRAY_BUFFER, vbo[17]);
        gl.glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, 0);
        gl.glEnableVertexAttribArray(0);

        gl.glActiveTexture(GL_TEXTURE0);
        gl.glBindTexture(GL_TEXTURE_CUBE_MAP, skyboxTexture);

        gl.glEnable(GL_CULL_FACE);
        gl.glFrontFace(GL_CCW);
        gl.glDisable(GL_DEPTH_TEST);
        gl.glDrawArrays(GL_TRIANGLES, 0, 36);
        gl.glEnable(GL_DEPTH_TEST);
        gl.glDisable(GL_CULL_FACE);
    }

    private void pan(float angle)
    {
        Vector3f newU = new Vector3f();
        Vector3f newN = new Vector3f();
        u.rotateAxis(angle, v.x, v.y, v.z, newU);
        n.rotateAxis(angle, v.x, v.y, v.z, newN);
        u.set(newU.normalize());
        n.set(newN.normalize());
    }

    private void pitch(float angle)
    {
        Vector3f newV = new Vector3f();
        Vector3f newN = new Vector3f();
        v.rotateAxis(angle, u.x, u.y, u.z, newV);
        n.rotateAxis(angle, u.x, u.y, u.z, newN);
        v.set(newV.normalize());
        n.set(newN.normalize());
    }

    private void moveLight(float dx, float dy, float dz)
    {
        lightX += dx;
        lightY += dy;
        lightZ += dz;
        followSunLight = false;
    }

    private float clamp(float x, float lo, float hi)
    {
        return Math.max(lo, Math.min(hi, x));
    }

    public void keyPressed(KeyEvent e)
    {
        switch (e.getKeyCode())
        {
            case KeyEvent.VK_ESCAPE: dispose(); System.exit(0); break;
            case KeyEvent.VK_W: cameraX -= n.x * cameraStep; cameraY -= n.y * cameraStep; cameraZ -= n.z * cameraStep; break;
            case KeyEvent.VK_S: cameraX += n.x * cameraStep; cameraY += n.y * cameraStep; cameraZ += n.z * cameraStep; break;
            case KeyEvent.VK_A: cameraX -= u.x * cameraStep; cameraY -= u.y * cameraStep; cameraZ -= u.z * cameraStep; break;
            case KeyEvent.VK_D: cameraX += u.x * cameraStep; cameraY += u.y * cameraStep; cameraZ += u.z * cameraStep; break;
            case KeyEvent.VK_Q: cameraX += v.x * cameraStep; cameraY += v.y * cameraStep; cameraZ += v.z * cameraStep; break;
            case KeyEvent.VK_E: cameraX -= v.x * cameraStep; cameraY -= v.y * cameraStep; cameraZ -= v.z * cameraStep; break;
            case KeyEvent.VK_LEFT: pan(cameraRot); break;
            case KeyEvent.VK_RIGHT: pan(-cameraRot); break;
            case KeyEvent.VK_UP: pitch(cameraRot); break;
            case KeyEvent.VK_DOWN: pitch(-cameraRot); break;
            case KeyEvent.VK_SPACE: showAxes = !showAxes; break;
            case KeyEvent.VK_1: case KeyEvent.VK_NUMPAD1: moveLight(-lightStep, 0.0f, 0.0f); break;
            case KeyEvent.VK_2: case KeyEvent.VK_NUMPAD2: moveLight(lightStep, 0.0f, 0.0f); break;
            case KeyEvent.VK_3: case KeyEvent.VK_NUMPAD3: moveLight(0.0f, 0.0f, -lightStep); break;
            case KeyEvent.VK_4: case KeyEvent.VK_NUMPAD4: moveLight(0.0f, 0.0f, lightStep); break;
            case KeyEvent.VK_5: case KeyEvent.VK_NUMPAD5: moveLight(0.0f, lightStep, 0.0f); break;
            case KeyEvent.VK_6: case KeyEvent.VK_NUMPAD6: moveLight(0.0f, -lightStep, 0.0f); break;
            case KeyEvent.VK_L: lightOn = !lightOn; break;
            case KeyEvent.VK_M: showLightMarker = !showLightMarker; break;
            case KeyEvent.VK_P:
				followSunLight = !followSunLight;
				if (!followSunLight)
				{
					lightX = -2.0f;
					lightY = 5.0f;
					lightZ = 2.0f;
				}
				break;
        }
    }

    public void keyReleased(KeyEvent e) {}
    public void keyTyped(KeyEvent e) {}

    public void reshape(GLAutoDrawable drawable, int x, int y, int width, int height)
    {
        aspectSetup();
        setupShadowBuffers();
    }

    public void dispose(GLAutoDrawable drawable) {}
    public static void main(String[] args) 
	{ 
		new scene(); 
	}
}
