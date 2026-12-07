package com.xadrez.interfaces;

import com.xadrez.engine.Jogo;
import processing.core.PApplet;
import processing.core.PConstants;

import java.awt.Color;

/** Sobreposição de vitória e controle para iniciar uma partida nova. */
public class ResultadoPartidaInterface extends ElementoDeInterface {
  private static final int SOMBRA = new Color(18, 20, 24, 185).getRGB();
  private static final int CARTAO = new Color(39, 42, 48).getRGB();
  private static final int BOTAO = new Color(110, 137, 77).getRGB();
  private static final int BOTAO_HOVER = new Color(129, 158, 91).getRGB();
  private static final int TEXTO = new Color(248, 247, 240).getRGB();

  private final Jogo jogo;
  private final TabuleiroInterface tabuleiro;

  public ResultadoPartidaInterface(float x, float y, float tamanho, Jogo jogo, TabuleiroInterface tabuleiro) {
    super(x, y, tamanho);
    this.jogo = jogo;
    this.tabuleiro = tabuleiro;
  }

  public String getMensagem() {
    return switch (jogo.getEstadoPartida()) {
      case VITORIA_BRANCO, DESISTENCIA_PRETO -> "Vitória das brancas!";
      case VITORIA_PRETO, DESISTENCIA_BRANCO -> "Vitória das pretas!";
      default -> null;
    };
  }

  @Override
  public void draw(PApplet p) {
    String mensagem = getMensagem();
    if (mensagem == null) return;

    p.pushStyle();
    p.fill(SOMBRA);
    p.rect(x, y, w, h);

    float cartaoW = w * 0.68f;
    float cartaoH = h * 0.30f;
    float cartaoX = x + (w - cartaoW) / 2;
    float cartaoY = y + (h - cartaoH) / 2;
    p.fill(CARTAO);
    p.rect(cartaoX, cartaoY, cartaoW, cartaoH, 12);

    p.fill(TEXTO);
    p.textAlign(PConstants.CENTER, PConstants.CENTER);
    p.textSize(27);
    p.text(mensagem, x + w / 2, cartaoY + cartaoH * 0.36f);

    float botaoW = cartaoW * 0.58f;
    float botaoH = 42;
    float botaoX = x + (w - botaoW) / 2;
    float botaoY = cartaoY + cartaoH * 0.63f;
    p.fill(mouseSobreBotao(p) ? BOTAO_HOVER : BOTAO);
    p.rect(botaoX, botaoY, botaoW, botaoH, 7);
    p.fill(TEXTO);
    p.textSize(16);
    p.text("Reiniciar jogo", botaoX + botaoW / 2, botaoY + botaoH / 2);
    p.popStyle();
  }

  private boolean mouseSobreBotao(PApplet p) {
    float cartaoW = w * 0.68f;
    float cartaoH = h * 0.30f;
    float botaoW = cartaoW * 0.58f;
    float botaoH = 42;
    float botaoX = x + (w - botaoW) / 2;
    float botaoY = y + (h - cartaoH) / 2 + cartaoH * 0.63f;
    return p.mouseX >= botaoX && p.mouseX <= botaoX + botaoW
        && p.mouseY >= botaoY && p.mouseY <= botaoY + botaoH;
  }

  @Override
  public void mouseClicked(PApplet p) {
    if (getMensagem() == null || !mouseSobreBotao(p)) return;
    jogo.reiniciar();
    tabuleiro.limparParaNovaPartida();
  }
}
