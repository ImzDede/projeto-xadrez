package com.xadrez.interfaces;
import processing.core.PApplet;
import processing.core.PConstants;

import java.awt.*;

public class BotaoInterface extends ElementoDeInterface {

  private final String texto;
  private final Runnable operacao;
  private int corFundo;
  private final int corTexto;
  private final int corHover;
  private final float raioCantos;

  public BotaoInterface(float x, float y, float w, float h, float raioCantos, int corFundo, int corTexto, int corHover, String texto, Runnable operacao) {
    super(x, y, w, h);
    this.raioCantos = raioCantos;
    this.texto = texto;
    this.operacao = operacao;
    this.corFundo = corFundo;
    this.corTexto = corTexto;
    this.corHover = corHover;
  }

  private boolean mouseHover(PApplet p) {
    return p.mouseX >= x && p.mouseX <= x + w && p.mouseY >= y && p.mouseY <= y + h;
  }

  public void setCorFundo(int corFundo) {
    this.corFundo = corFundo;
  }

  public void setY(float y) {
    this.y = y;
  }

  @Override
  public void draw(PApplet p) {
    p.pushStyle();
    p.fill(corFundo);
    p.rect(x, y, w, h, raioCantos);
    p.fill(corTexto);
    p.textAlign(PConstants.CENTER, PConstants.CENTER);
    p.textSize(h*0.4f);
    p.text(texto, x + w / 2, y + h / 2);
    if (mouseHover(p)) {
      p.fill(corHover);
      p.rect(x, y, w, h, raioCantos);
    }
    p.popStyle();
  }

  public void mouseClicked(PApplet p) {
    if (mouseHover(p)) {
      operacao.run();
    }
  }
}
