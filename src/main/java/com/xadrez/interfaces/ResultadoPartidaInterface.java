package com.xadrez.interfaces;

import com.xadrez.engine.Jogo;
import processing.core.PApplet;
import processing.core.PConstants;

public class ResultadoPartidaInterface extends ElementoDeInterface {
  private final Jogo jogo;
  private final TabuleiroInterface tabuleiro;
  private final float cartaoW;
  private final float cartaoH;
  private final float cartaoX;
  private final float cartaoY;
  private final BotaoInterface botaoReiniciar;
  private final BotaoInterface botaoFechar;
  private String mensagem;
  private String descricao;

  public ResultadoPartidaInterface(float x, float y, float tamanho, Jogo jogo, TabuleiroInterface tabuleiro) {
    super(x, y, tamanho);
    this.jogo = jogo;
    this.tabuleiro = tabuleiro;
    this.setMensagemDescricao();
    cartaoW = w * 0.68f;
    cartaoH = h * 0.30f;
    cartaoX = x + (w - cartaoW) / 2;
    cartaoY = y + (h - cartaoH) / 2;

    float botaoW = cartaoW * 0.58f;
    float botaoH = 42;
    float botaoX = x + (w - botaoW) / 2;
    float botaoY = cartaoY + cartaoH * 0.63f;
    Runnable operacao = () -> {
      jogo.reiniciar();
      tabuleiro.limparParaNovaPartida();
      tabuleiro.removerResultadoPartidaInterface();
    };
    botaoReiniciar = new BotaoInterface(
            botaoX,
            botaoY,
            botaoW,
            botaoH,
            7f,
            Cores.RESULTADO_BOTAO,
            Cores.RESULTADO_TEXTO,
            Cores.HOVER,
            "Reiniciar Jogo",
            operacao);

    float tamanhoBFechar = cartaoW/14.5f;
    botaoFechar = new BotaoInterface(
            cartaoX + cartaoW - tamanhoBFechar - 12f,
            cartaoY + 12f,
            tamanhoBFechar,
            tamanhoBFechar,
            0f,
            Cores.RESULTADO_BOTAO_FECHAR,
            Cores.RESULTADO_TEXTO,
            Cores.HOVER,
            "x",
            tabuleiro::removerResultadoPartidaInterface
    );
  }

  public void setMensagemDescricao() {
    this.mensagem = switch (jogo.getEstadoPartida()) {
      case VITORIA_BRANCO, DESISTENCIA_PRETO -> "Vitória das brancas!";
      case VITORIA_PRETO, DESISTENCIA_BRANCO -> "Vitória das pretas!";
      case EMPATE_AFOGAMENTO, EMPATE_MATERIAL, EMPATE_50_LANCES, EMPATE_TRIPLA_REPETICAO -> "Empate";
      default -> null;
    };

    this.descricao = switch (jogo.getEstadoPartida()) {
      case DESISTENCIA_BRANCO, DESISTENCIA_PRETO -> "Por desistência";
      case VITORIA_BRANCO, VITORIA_PRETO -> "Por xeque-mate";
      case EMPATE_AFOGAMENTO -> "Por afogamento";
      case EMPATE_MATERIAL -> "Por falta de material";
      case EMPATE_50_LANCES -> "Pela regra dos 50 lances";
      case EMPATE_TRIPLA_REPETICAO -> "Por tripla repetição";
      default -> null;
    };
  }

  @Override
  public void draw(PApplet p) {
    if (mensagem == null) return;

    p.pushStyle();
    p.fill(Cores.RESULTADO_SOMBRA.getRGB());
    p.rect(x, y, w, h);

    p.fill(Cores.RESULTADO_CARTAO.getRGB());
    p.rect(cartaoX, cartaoY, cartaoW, cartaoH, 12);

    p.fill(Cores.RESULTADO_TEXTO.getRGB());
    p.textAlign(PConstants.CENTER, PConstants.CENTER);
    p.textSize(27);
    p.text(mensagem, x + w / 2, cartaoY + cartaoH * 0.36f);
    p.textSize(18);
    p.text(descricao, x + w / 2, cartaoY + cartaoH * 0.5f);

    p.popStyle();

    botaoReiniciar.draw(p);
    botaoFechar.draw(p);
  }

  @Override
  public void mouseClicked(PApplet p) {
    if (mensagem == null) return;
    botaoReiniciar.mouseClicked(p);
    botaoFechar.mouseClicked(p);
  }
}
