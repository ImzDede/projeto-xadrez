package com.xadrez.interfaces;

import com.xadrez.engine.Jogo;
import com.xadrez.engine.enums.EstadoPartida;
import com.xadrez.engine.lances.MeioLanceHistorico;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.event.MouseEvent;

import java.util.ArrayList;

public class HistoricoInterface extends ElementoDeInterface {
  private final float TOPO_LISTA;
  private final float ALTURA_LINHA;
  private final float ALTURA_RODAPE;
  private final float ALTURA_CABECALHO;
  private final float TAMANHO_H1;
  private final float TAMANHO_H2;
  private final float X_TITULO;
  private final float X_COLUNA_1;
  private final float X_COLUNA_2;
  private final float X_COLUNA_3;

  private final Jogo jogo;
  private final TabuleiroInterface tabuleiro;
  private float deslocamento;
  private int indiceBotaoSelecionado;
  private final ArrayList<BotaoInterface> botoesLances;
  private final BotaoInterface botaoVoltar;

  public HistoricoInterface(float x, float y, float w, float h, Jogo jogo, TabuleiroInterface tabuleiro) {
    super(x, y, w, h);
    TOPO_LISTA = h * 0.175f;
    ALTURA_LINHA = h * 0.06f;
    ALTURA_RODAPE = h / 12;
    ALTURA_CABECALHO = y + h*0.14f;
    TAMANHO_H1 = h*0.04f;
    TAMANHO_H2 = h*0.02f;
    X_TITULO = x + w * 0.075f;
    X_COLUNA_1 = x + w * 0.125f;
    X_COLUNA_2 = x + w * 0.25f;
    X_COLUNA_3 = x + w * 0.625f;

    this.jogo = jogo;
    this.tabuleiro = tabuleiro;
    botoesLances = new ArrayList<>();
    indiceBotaoSelecionado = -1;
    botaoVoltar = new BotaoInterface(
            x + w * 0.04f,
            y + h - h * 0.07f,
            w * 0.92f,
            h * 0.05f,
            5,
            Cores.CINZA_3,
            Cores.TEXTO,
            Cores.HOVER,
            "Voltar à posição atual",
            () -> {
              tabuleiro.sairVisualizacaoHistorica();
              atualizarSelecionado(-1);
              tabuleiro.verificarECriarResultadoPartidaInterface(this);
            });
  }

  private float yLinha(int indice) {
    int numeroRodada = indice / 2;
    float areaTopo = y + TOPO_LISTA;
    return areaTopo + numeroRodada * ALTURA_LINHA - deslocamento;
  }

  private void atualizarSelecionado(int indice) {
    int indiceAnterior = this.indiceBotaoSelecionado;
    if (indiceAnterior != -1) {
      int cor = indiceAnterior == botoesLances.size() - 1 ? Cores.MARROM : Cores.CINZA_2;
      botoesLances.get(indiceAnterior).setCorFundo(cor);
    }
    if (indice != -1) {
      botoesLances.get(indice).setCorFundo(Cores.VERDE_BOTAO);
    }
    indiceBotaoSelecionado = indice;
  }

  private BotaoInterface botaoPorIndice(int indice) {
    MeioLanceHistorico ultimoMeioLance = jogo.getMeioLance(indice);
    return new BotaoInterface(
            indice % 2 == 0 ? X_COLUNA_2 : X_COLUNA_3,
            this.yLinha(indice),
            w * 0.3f,
            ALTURA_LINHA * 0.85f,
            4f,
            Cores.MARROM,
            Cores.TEXTO, Cores.HOVER,
            ultimoMeioLance.getLanceRealizado().getNotacao(),
            () -> {
              tabuleiro.visualizarLance(indice);
              atualizarSelecionado(indice);
            });
  }

  public void adicionarNovoBotao() {
    int indice = jogo.getIndexUltimoMeioLance();
    BotaoInterface botaoPassado = !botoesLances.isEmpty() ? this.botoesLances.getLast() : null;
    if (botaoPassado != null) {
      botaoPassado.setCorFundo(Cores.CINZA_2);
    }
    BotaoInterface botaoNovo = botaoPorIndice(indice);
    this.botoesLances.add(botaoNovo);
  }

  public void limparBotoes() {
    botoesLances.clear();
  }

  private void atualizarAlturaBotoes() {
    for (int i = 0; i < this.botoesLances.size(); i++) {
      BotaoInterface b = this.botoesLances.get(i);
      float y = yLinha(i);
      b.setY(y);
    }
  }

  private void desenharScrollavel(PApplet p) {
    float areaTopo = y + TOPO_LISTA;
    float areaBase = y + h - ALTURA_RODAPE;
    p.clip(x, areaTopo, w, areaBase - areaTopo);
    for (int i = 0; i < botoesLances.size(); i++) {
      if (i % 2 == 0) {
        int rodada = i / 2;
        float linhaY = this.yLinha(i);
        p.fill(Cores.TEXTO_SECUNDARIO);
        p.textSize(h*0.02f);
        p.textAlign(PConstants.CENTER, PConstants.CENTER);
        p.text(Integer.toString(rodada + 1), X_COLUNA_1, linhaY + ALTURA_LINHA / 2);
      }
      botoesLances.get(i).draw(p);
    }
    p.noClip();
  }

  private void desenharTitulos(PApplet p) {
    p.fill(Cores.CINZA_1);
    p.rect(x, y, w, h);
    p.fill(Cores.TEXTO);
    p.textAlign(PConstants.LEFT, PConstants.TOP);
    p.textSize(TAMANHO_H1);
    p.text("Histórico", X_TITULO, y + h*0.02f);
    p.fill(Cores.TEXTO_SECUNDARIO);
    p.textSize(TAMANHO_H2);
    p.text("Clique em um lance para ver a posição", X_TITULO, y + h*0.075f);
  }

  private void desenharCabecalhos(PApplet p) {
    p.fill(Cores.TEXTO_SECUNDARIO);
    p.textSize(TAMANHO_H2);
    p.textAlign(PConstants.CENTER, PConstants.CENTER);
    p.text("Lance", X_COLUNA_1, ALTURA_CABECALHO);
    p.textAlign(PConstants.LEFT, PConstants.CENTER);
    p.text("Brancas", X_COLUNA_2, ALTURA_CABECALHO);
    p.text("Pretas", X_COLUNA_3, ALTURA_CABECALHO);
  }

  @Override
  public void draw(PApplet p) {
    this.desenharTitulos(p);
    this.desenharCabecalhos(p);
    this.desenharScrollavel(p);

    p.fill(Cores.CINZA_2);
    p.rect(x + w * 0.04f, y + h - h * 0.07f, w * 0.92f, h * 0.05f, 5);
    p.fill(Cores.TEXTO);
    p.textSize(h * 0.02f);
    p.textAlign(PConstants.CENTER, PConstants.CENTER);
    p.text("Partida na posição atual", x + w * 0.5f, y + h*0.955f);

    if (indiceBotaoSelecionado != -1) {
      this.botaoVoltar.draw(p);
    }
  }

  private float maxDeslocamento(int totalLances) {
    float alturaVisivel = h - TOPO_LISTA - ALTURA_RODAPE;
    return Math.max(0, ((totalLances + 1) / 2) * ALTURA_LINHA - alturaVisivel);
  }

  public void mouseClicked(PApplet p) {
    if (indiceBotaoSelecionado != -1) {
      this.botaoVoltar.mouseClicked(p);
    }
    if (jogo.getEstadoPartida() != EstadoPartida.AGUARDANDO_PROMOCAO) {
      if (p.mouseX < x || p.mouseX >= x + w || p.mouseY < y || p.mouseY >= y + h) return;


      if (p.mouseY < y + TOPO_LISTA || p.mouseY >= y + h - ALTURA_RODAPE) return;

      for (BotaoInterface b : this.botoesLances) {
        b.mouseClicked(p);
      }
    }
  }

  public void mouseWheel(MouseEvent event) {
    if (event.getX() < x || event.getX() >= x + w || event.getY() < y + TOPO_LISTA
            || event.getY() >= y + h - ALTURA_RODAPE) return;
    deslocamento = PApplet.constrain(deslocamento + event.getCount() * ALTURA_LINHA,
            0, maxDeslocamento(jogo.getTotalMeiosLances()));

    this.atualizarAlturaBotoes();
  }
}
