package com.foldlines.wall;

import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.util.Log;
import android.view.Surface;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

// Holds the OpenGL ES surface, full-screen quad and shader program.
class Gl {
  EGLDisplay dpy;
  EGLContext ctx;
  EGLSurface surf = EGL14.EGL_NO_SURFACE;
  int prog;
  final FloatBuffer quad = ByteBuffer.allocateDirect(32).order(ByteOrder.nativeOrder())
      .asFloatBuffer();

  Gl() {
    quad.put(new float[] { -1, -1, 1, -1, -1, 1, 1, 1 }).position(0);
  }

  void init(Surface s, String fragSource) {
    dpy = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY);
    EGL14.eglInitialize(dpy, null, 0, null, 0);
    EGLConfig[] c = new EGLConfig[1];
    EGL14.eglChooseConfig(dpy, new int[] { EGL14.EGL_RENDERABLE_TYPE,
        EGL14.EGL_OPENGL_ES2_BIT, EGL14.EGL_RED_SIZE, 8, EGL14.EGL_GREEN_SIZE, 8,
        EGL14.EGL_BLUE_SIZE, 8, EGL14.EGL_NONE }, 0, c, 0, 1, new int[1], 0);
    ctx = EGL14.eglCreateContext(dpy, c[0], EGL14.EGL_NO_CONTEXT,
        new int[] { EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE }, 0);
    surf = EGL14.eglCreateWindowSurface(dpy, c[0], s, new int[] { EGL14.EGL_NONE }, 0);
    EGL14.eglMakeCurrent(dpy, surf, surf, ctx);
    prog = GLES20.glCreateProgram();
    compile(GLES20.GL_VERTEX_SHADER,
        "attribute vec2 a; void main(){ gl_Position = vec4(a,0.0,1.0); }");
    compile(GLES20.GL_FRAGMENT_SHADER, fragSource);
    GLES20.glBindAttribLocation(prog, 0, "a");
    GLES20.glLinkProgram(prog);
  }

  void compile(int type, String src) {
    int s = GLES20.glCreateShader(type);
    GLES20.glShaderSource(s, src);
    GLES20.glCompileShader(s);
    Log.i("FoldLines", GLES20.glGetShaderInfoLog(s));
    GLES20.glAttachShader(prog, s);
  }

  void release() {
    if (surf == EGL14.EGL_NO_SURFACE)
      return;
    EGL14.eglMakeCurrent(dpy, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
    EGL14.eglDestroySurface(dpy, surf);
    EGL14.eglDestroyContext(dpy, ctx);
    surf = EGL14.EGL_NO_SURFACE;
  }

  void begin(int w, int h) {
    GLES20.glViewport(0, 0, w, h);
    GLES20.glUseProgram(prog);
  }

  int loc(String n) {
    return GLES20.glGetUniformLocation(prog, n);
  }

  void draw() {
    GLES20.glVertexAttribPointer(0, 2, GLES20.GL_FLOAT, false, 0, quad);
    GLES20.glEnableVertexAttribArray(0);
    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
    EGL14.eglSwapBuffers(dpy, surf);
  }
}
