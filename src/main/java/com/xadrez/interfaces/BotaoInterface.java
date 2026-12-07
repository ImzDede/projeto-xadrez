package com.xadrez.interfaces;
import processing.core.PApplet;
import processing.core.PConstants;

import java.awt.*;

public class BotaoInterface extends ElementoDeInterface {

  private final String texto;
  private final Runnable operacao;
  private Color corFundo;
  private Color corTexto;
  private final Color corHover;
  private final float raioCantos;


  public BotaoInterface(float x, float y, float w, float h, float raioCantos, Color corFundo, Color corTexto, Color corHover, String texto, Runnable operacao) {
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

  private void setCorTexto(Color corTexto) {
    this.corTexto = corTexto;
  }

  private void setCorFundo(Color corFundo) {
    this.corFundo = corFundo;
  }

  @Override
  public void draw(PApplet p) {
    p.pushStyle();
    p.fill(corFundo.getRGB());
    p.rect(x, y, w, h, raioCantos);
    p.fill(corTexto.getRGB());
    p.textAlign(PConstants.CENTER, PConstants.CENTER);
    p.textSize(h*0.5f);
    p.text(texto, x + w / 2, y + h / 2);
    if (mouseHover(p)) {
      p.fill(corHover.getRGB());
      p.rect(x, y, w, h, raioCantos);
    }
    p.popStyle();
  }

  @Override
  public void mouseClicked(PApplet p) {
    if (mouseHover(p)) {
      operacao.run();
    }
  }
}
