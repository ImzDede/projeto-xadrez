package com.xadrez.interfaces;

import com.xadrez.App;
import com.xadrez.engine.Jogo;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.utilitarios.Utils;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.core.PImage;

import java.util.ArrayList;

public class JogadorInterface extends ElementoDeInterface {

  private final CorPeca corJogador;
  private final String titulo;
  private int vantagemPontos;
  private ArrayList<TipoPeca> pecasCapturadas;
  private Jogo jogo;
  BotaoInterface botaoDesistir;

  public JogadorInterface(float x, float y, float w, float h, CorPeca corJogador, Jogo jogo) {
    super(x, y, w, h);
    this.corJogador = corJogador;
    pecasCapturadas = new ArrayList<>();
    this.jogo = jogo;
    titulo = corJogador == CorPeca.BRANCO ? "Brancas" : "Pretas";
    botaoDesistir = new BotaoInterface(
            x + w/2,
            y+h/4,
            w/6,
            h/2,
            5,
            Cores.CINZA_2,
            Cores.TEXTO,
            Cores.HOVER,
            "Desistir",
            () -> {
              jogo.desistir(corJogador);
            });
  }

  public void atualizarCapturadasEPontos(int indexMeioLanceVisualizado) {
    pecasCapturadas = jogo.getCapturadas(corJogador, indexMeioLanceVisualizado);
    int pontosCor = jogo.getPontuacao(corJogador, indexMeioLanceVisualizado);
    int pontosOutro = jogo.getPontuacao(Utils.corInversa(corJogador), indexMeioLanceVisualizado);
    int pontosRelacao = pontosCor - pontosOutro;
    vantagemPontos = pontosRelacao > 0 ? pontosRelacao : 0;
  }

  private void desenharFundoETitulo(PApplet p) {
    p.fill(Cores.CINZA_1);
    p.rect(x, y, w, h);
    p.fill(Cores.TEXTO);
    p.textAlign(PConstants.LEFT, PConstants.CENTER);
    p.textSize(w * 0.03f);
    p.text(titulo, x + w * 0.02f, y + h / 3);
  }

  private void desenharCapturadasEPontos(PApplet p) {
    int qntdCapturadas = pecasCapturadas.size();
    for (int i = 0; i < qntdCapturadas; i++) {
      TipoPeca peca = pecasCapturadas.get(i);
      PImage imagem = App.imagensPecas[Utils.corInversa(corJogador).ordinal()][peca.ordinal()];
      float t = h / 6;
      p.image(imagem, x + w * 0.02f + (t + w * 0.005f) * i, y + h / 1.8f, t, t);
    }
    if (vantagemPontos > 0) {
      p.fill(Cores.TEXTO_SECUNDARIO);
      p.textAlign(PConstants.LEFT, PConstants.CENTER);
      p.textSize(w * 0.015f);
      String vantagem = "+" + vantagemPontos;
      p.text(vantagem, x + w * 0.02f + (h/6 + w * 0.005f) * qntdCapturadas, y + h / 1.8f + h/12);
    }
  }

  @Override
  public void draw(PApplet p) {
    this.desenharFundoETitulo(p);
    this.desenharCapturadasEPontos(p);
    this.botaoDesistir.draw(p);
  }

  public void mouseClicked(PApplet p) {
    this.botaoDesistir.mouseClicked(p);
  }
}
