package com.jeremykenedy.helioslightfield;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.preference.PreferenceManager;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

final class HeliosLightfieldSceneView extends GLSurfaceView implements GLSurfaceView.Renderer {
  private static final int SEGMENTS = 256;
  private static final String VERTEX =
      "precision highp float; attribute vec2 aPosition; varying mediump vec3 vLight; varying"
          + " mediump float vAcross;uniform float"
          + " uTime,uStrand,uShape,uTwist,uWidth,uScale,uAspect,uCamera,uPalette;uniform mediump float uPass;vec3"
          + " curve(float a){float f=uStrand;float t=uTime;vec3 p;if(uShape<.5){float"
          + " r=.65+.08*sin(a*3.+t+f);p=vec3(cos(a)*r,sin(a)*r,.26*sin(a*2.+t*.7+f));}else"
          + " if(uShape<1.5){p=vec3(.76*sin(a),.46*sin(a*2.+t*.3+f*.1),.35*cos(a*3.+t*.4));}else"
          + " if(uShape<2.5){float"
          + " b=a*2.;p=vec3(.4*cos(b+t*.2),a*.28-.88,.4*sin(b+t*.2));}else{float"
          + " r=.57+.19*cos(a*5.+t*.24);p=vec3(r*cos(a),r*sin(a),.2*sin(a*3.+t*.3));}p.xy*=1.+.06*f;float"
          + " b=f*.32+t*.21;float c=cos(b),s=sin(b);"
          + "p.yz=mat2(c,-s,s,c)*p.yz;b=t*.13+f*.19;p.xz=mat2(cos(b),-sin(b),sin(b),cos(b))*p.xz;"
          + "p.x+=.05*sin(t*.27+f);p.y+=.04*cos(t*.21+f);if(uCamera>.5){float"
          + " q=.2*sin(t*.11);p.xz=mat2(cos(q),-sin(q),sin(q),cos(q))*p.xz;}if(uCamera>1.5)p.xy+=vec2(.13*sin(t*.17),.09*cos(t*.13));return"
          + " p*uScale;}vec2 project(vec3 p){return p.xy*2.2/(2.7-p.z);}void main(){float"
          + " a=aPosition.x*6.2831853;vec3 p=curve(a);vec2 center=project(p);vec2"
          + " ahead=project(curve(a+.001));vec2 tangent=normalize(ahead-center+vec2(.000001));vec2"
          + " normal=vec2(-tangent.y,tangent.x);float"
          + " twist=.48+.52*abs(cos(a*uTwist*3.+uTime*.8+uStrand));float"
          + " wide=uWidth*(uPass>.5?5.:1.)*twist*2.7/(2.7-p.z);vec2"
          + " screen=center+normal*aPosition.y*wide;screen.x/=uAspect;"
          + "gl_Position=vec4(screen,0.,1.);vAcross=aPosition.y;vec3"
          + " warm=mix(vec3(1.,.13,.018),vec3(1.,.86,.51),.5+.5*sin(a+uStrand*.7));vec3"
          + " cool=mix(vec3(.08,.18,1.),vec3(.5,1.,1.),.5+.5*sin(a+uStrand*.7));"
          + "vec3 hue=uPalette<.5?warm:uPalette<1.5?cool:uPalette<2.5?mix(vec3(.02,.35,.21),vec3(.52,1.,.64),.5+.5*sin(a+uStrand)):uPalette<3.5?mix(vec3(.9,.12,.25),vec3(1.,.77,.56),.5+.5*sin(a+uStrand)):.5+.5*cos(vec3(0.,2.1,4.2)+a+uTime*.24);vLight=hue*(.55+.45*(p.z+1.)*.5);}";
  private static final String FRAGMENT =
      "precision mediump float; varying mediump vec3 vLight; varying mediump float vAcross; uniform"
          + " float uGlow,uPass;void main(){float x=abs(vAcross);float"
          + " a=exp(-x*x*(uPass>.5?4.:2.));a*=1.-smoothstep(.8,1.,x);vec3 col=vLight;"
          + "if(uPass<.5)col=mix(col,vec3(1.),.6*pow(1.-x,5.));"
          + "gl_FragColor=vec4(col,a*uGlow*(uPass>.5?.14:.85));}";
  private static final String BACK_VERTEX =
      "attribute vec2 aPosition;varying mediump vec2 uv;void"
          + " main(){uv=aPosition;gl_Position=vec4(aPosition,0.,1.);}";
  private static final String BACK_FRAGMENT =
      "precision mediump float;varying mediump vec2 uv;uniform float uTime,uBackground;"
          + "void main(){vec3 color=vec3(0.);if(uBackground>.5){"
          + "float a=exp(-dot(uv-vec2(.23*sin(uTime*.12),.12*cos(uTime*.16)),uv)*1.7);"
          + "color=vec3(.006,.011,.026)+vec3(.012,.024,.06)*a;"
          + "if(uBackground>1.5)color+=vec3(.027,.008,.036)*(1.+sin(uv.x*3.+uTime*.14))*a;}"
          + "gl_FragColor=vec4(color,1.);}";

  private final FloatBuffer ribbon, quad;
  private final LightOptions options;
  private final LightControls controls;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private int program, background, position;
  private int time, strand, pass, backgroundTime;
  private int width, height, backgroundPosition;
  private long startedAt;
  private float elapsed;
  private volatile boolean running;
  private final Runnable tick =
      new Runnable() {
        @Override
        public void run() {
          if (!running) return;
          requestRender();
          handler.postDelayed(this, 1000 / controls.frameRate);
        }
      };

  HeliosLightfieldSceneView(Context context) {
    super(context);
    SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
    Random random = new Random();
    boolean randomize = prefs.getBoolean("randomize_all", false);
    options =
        LightOptions.resolve(
            prefs.getString("speed", "slow"),
            prefs.getString("density", "balanced"),
            prefs.getString("glow", "luminous"),
            prefs.getString("palette", "solar"),
            randomize,
            random);
    String[] values = new String[LightControls.SCHEMA.length];
    for (int i = 0; i < values.length; i++) {
      String[] spec = LightControls.SCHEMA[i];
      values[i] = prefs.getString(spec[0], spec[2]);
    }
    controls = new LightControls(values, randomize, random);
    ribbon = buffer(LightGeometry.ribbonVertices());
    quad = buffer(LightGeometry.quadVertices());
    setEGLContextClientVersion(2);
    setEGLConfigChooser(8, 8, 8, 0, 0, 0);
    setPreserveEGLContextOnPause(true);
    setRenderer(this);
    setRenderMode(RENDERMODE_WHEN_DIRTY);
  }

  private static FloatBuffer buffer(float[] values) {
    FloatBuffer result =
        ByteBuffer.allocateDirect(values.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
    result.put(values).position(0);
    return result;
  }

  @Override
  protected void onSizeChanged(int w, int h, int oldW, int oldH) {
    super.onSizeChanged(w, h, oldW, oldH);
    if (w <= 0 || h <= 0) return;
    float scale = Math.min(1f, (float) controls.resolution / Math.max(w, h));
    getHolder()
        .setFixedSize(Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale)));
  }

  void start() {
    if (running) return;
    startedAt = System.nanoTime();
    running = true;
    onResume();
    handler.post(tick);
  }

  void stop() {
    if (!running) return;
    elapsed += (System.nanoTime() - startedAt) * .000000001f;
    running = false;
    handler.removeCallbacks(tick);
    onPause();
  }

  @Override
  protected void onDetachedFromWindow() {
    stop();
    super.onDetachedFromWindow();
  }

  @Override
  public void onSurfaceCreated(GL10 unused, EGLConfig config) {
    program = createProgram(VERTEX, FRAGMENT);
    background = createProgram(BACK_VERTEX, BACK_FRAGMENT);
    position = GLES20.glGetAttribLocation(program, "aPosition");
    time = GLES20.glGetUniformLocation(program, "uTime");
    strand = GLES20.glGetUniformLocation(program, "uStrand");
    pass = GLES20.glGetUniformLocation(program, "uPass");
    backgroundTime = GLES20.glGetUniformLocation(background, "uTime");
    backgroundPosition = GLES20.glGetAttribLocation(background, "aPosition");
    GLES20.glUseProgram(program);
    uniform(program, "uShape", controls.shape);
    uniform(program, "uTwist", controls.twist);
    uniform(program, "uWidth", controls.thickness);
    uniform(program, "uScale", controls.scale);
    uniform(program, "uCamera", controls.camera);
    uniform(program, "uPalette", options.palette);
    uniform(program, "uGlow", options.glow);
    GLES20.glUseProgram(background);
    uniform(background, "uBackground", controls.background);
  }

  @Override
  public void onSurfaceChanged(GL10 unused, int w, int h) {
    width = w;
    height = h;
    GLES20.glViewport(0, 0, w, h);
    GLES20.glUseProgram(program);
    uniform(program, "uAspect", (float) w / Math.max(1, h));
  }

  @Override
  public void onDrawFrame(GL10 unused) {
    if (!running || width == 0 || height == 0) return;
    float seconds =
        (elapsed + (System.nanoTime() - startedAt) * .000000001f)
            * options.speed
            * controls.direction;
    GLES20.glDisable(GLES20.GL_BLEND);
    GLES20.glUseProgram(background);
    GLES20.glUniform1f(backgroundTime, seconds);
    int attr = backgroundPosition;
    GLES20.glEnableVertexAttribArray(attr);
    quad.position(0);
    GLES20.glVertexAttribPointer(attr, 2, GLES20.GL_FLOAT, false, 0, quad);
    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    GLES20.glDisableVertexAttribArray(attr);
    GLES20.glUseProgram(program);
    GLES20.glUniform1f(time, seconds);
    GLES20.glEnable(GLES20.GL_BLEND);
    GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE);
    GLES20.glEnableVertexAttribArray(position);
    ribbon.position(0);
    GLES20.glVertexAttribPointer(position, 2, GLES20.GL_FLOAT, false, 0, ribbon);
    for (int layer = 1; layer >= 0; layer--) {
      GLES20.glUniform1f(pass, layer);
      for (int i = 0; i < (int) options.density; i++) {
        GLES20.glUniform1f(strand, i);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, (SEGMENTS + 1) * 2);
      }
    }
    GLES20.glDisableVertexAttribArray(position);
  }

  private static void uniform(int program, String name, float value) {
    GLES20.glUniform1f(GLES20.glGetUniformLocation(program, name), value);
  }

  private static int createProgram(String vertexSource, String fragmentSource) {
    int vertex = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource);
    int fragment = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource);
    int result = GLES20.glCreateProgram();
    GLES20.glAttachShader(result, vertex);
    GLES20.glAttachShader(result, fragment);
    GLES20.glLinkProgram(result);
    int[] status = new int[1];
    GLES20.glGetProgramiv(result, GLES20.GL_LINK_STATUS, status, 0);
    GLES20.glDeleteShader(vertex);
    GLES20.glDeleteShader(fragment);
    if (status[0] == 0) throw new IllegalStateException(GLES20.glGetProgramInfoLog(result));
    return result;
  }

  private static int compileShader(int type, String source) {
    int shader = GLES20.glCreateShader(type);
    GLES20.glShaderSource(shader, source);
    GLES20.glCompileShader(shader);
    int[] status = new int[1];
    GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
    if (status[0] == 0) throw new IllegalStateException(GLES20.glGetShaderInfoLog(shader));
    return shader;
  }
}
