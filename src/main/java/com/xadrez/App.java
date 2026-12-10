package com.xadrez;

import com.xadrez.engine.Jogo;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.interfaces.TabuleiroInterface;
import com.xadrez.interfaces.HistoricoInterface;
import processing.core.PApplet;
import processing.core.PImage;
import processing.event.MouseEvent;

public class App extends PApplet {

  static int tamanhoTabuleiro = 750;
  static Jogo jogo = new Jogo();
  static TabuleiroInterface tabuleiroInterface = new TabuleiroInterface(0, tamanhoTabuleiro *0.125f, tamanhoTabuleiro, jogo);
  static HistoricoInterface historicoInterface = new HistoricoInterface(tamanhoTabuleiro, tamanhoTabuleiro *0.125f, tamanhoTabuleiro *0.5f, tamanhoTabuleiro, jogo, tabuleiroInterface);
  public static PImage[][] imagensPecas;

  private void carregarImagens() {
    imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.PEAO.ordinal()] = loadImage("assets/bPeao.png");
    imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.CAVALO.ordinal()] = loadImage("assets/bCavalo.png");
    imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.BISPO.ordinal()] = loadImage("assets/bBispo.png");
    imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.TORRE.ordinal()] = loadImage("assets/bTorre.png");
    imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.DAMA.ordinal()] = loadImage("assets/bDama.png");
    imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.REI.ordinal()] = loadImage("assets/bRei.png");

    imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.PEAO.ordinal()] = loadImage("assets/pPeao.png");
    imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.CAVALO.ordinal()] = loadImage("assets/pCavalo.png");
    imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.BISPO.ordinal()] = loadImage("assets/pBispo.png");
    imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.TORRE.ordinal()] = loadImage("assets/pTorre.png");
    imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.DAMA.ordinal()] = loadImage("assets/pDama.png");
    imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.REI.ordinal()] = loadImage("assets/pRei.png");
  }

  @Override
  public void settings() {
    size((int) (tamanhoTabuleiro *1.5), (int) (tamanhoTabuleiro *1.25));
  }

  @Override
  public void setup() {
    imagensPecas = new PImage[CorPeca.values().length][TipoPeca.values().length];
    carregarImagens();
    this.noStroke();
  }

  @Override
  public void draw() {
    tabuleiroInterface.draw(this);
    historicoInterface.draw(this);
  }

  @Override
  public void mouseClicked() {
    tabuleiroInterface.mouseClicked(this, historicoInterface);
    historicoInterface.mouseClicked(this);
  }

  @Override
  public void mouseWheel(MouseEvent event) {
    historicoInterface.mouseWheel(event);
  }

  public static void main(String[] args) {
    PApplet.main("com.xadrez.App");
  }
}
