package com.xadrez.interfaces;

import processing.core.PApplet;

public abstract class ElementoDeInterface {
  float x;
  float y;
  float w;
  float h;

  public ElementoDeInterface(float x, float y, float tamanho) {
    this.x = x;
    this.y = y;
    this.w = tamanho;
    this.h = tamanho;
  }

  public ElementoDeInterface(float x, float y, float w, float h) {
    this.x = x;
    this.y = y;
    this.w = w;
    this.h = h;
  }

  abstract public void draw(PApplet p);
  abstract public void mouseClicked(PApplet p);

}
