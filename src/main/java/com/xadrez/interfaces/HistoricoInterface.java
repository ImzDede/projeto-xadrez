package com.xadrez.interfaces;

import com.xadrez.engine.Jogo;
import com.xadrez.engine.enums.EstadoPartida;
import com.xadrez.engine.lances.MeioLanceHistorico;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.event.MouseEvent;

import java.awt.Color;

/**
 * Painel de leitura do histórico; a navegação delega a seleção visual ao tabuleiro.
 */
public class HistoricoInterface extends ElementoDeInterface {
  private static final int FUNDO = new Color(35, 37, 42).getRGB();
  private static final int FUNDO_LINHA = new Color(48, 51, 58).getRGB();
  private static final int FUNDO_SELECIONADO = new Color(93, 112, 67).getRGB();
  private static final int FUNDO_ULTIMO = new Color(91, 67, 43).getRGB();
  private static final int TEXTO = new Color(239, 238, 232).getRGB();
  private static final int TEXTO_SECUNDARIO = new Color(177, 181, 188).getRGB();
  private static final float TOPO_LISTA = 104;
  private static final float ALTURA_LINHA = 36;
  private static final float ALTURA_RODAPE = 50;

  private final Jogo jogo;
  private final TabuleiroInterface tabuleiro;
  private float deslocamento;
  private int totalLancesAnterior;

  public HistoricoInterface(float x, float y, float w, float h, Jogo jogo, TabuleiroInterface tabuleiro) {
    super(x, y, w, h);
    this.jogo = jogo;
    this.tabuleiro = tabuleiro;
  }

  @Override
  public void draw(PApplet p) {
    int totalLances = jogo.getTotalMeiosLances();
    if (totalLances > totalLancesAnterior && !tabuleiro.estaVisualizandoHistorico()) {
      deslocamento = maxDeslocamento(totalLances);
    }
    totalLancesAnterior = totalLances;
    deslocamento = PApplet.constrain(deslocamento, 0, maxDeslocamento(totalLances));

    p.fill(FUNDO);
    p.rect(x, y, w, h);
    p.fill(TEXTO);
    p.textAlign(PConstants.LEFT, PConstants.TOP);
    p.textSize(22);
    p.text("Histórico", x + 16, y + 14);
    p.fill(TEXTO_SECUNDARIO);
    p.textSize(12);
    p.text("Clique em um lance para ver a posição", x + 16, y + 45);

    p.fill(TEXTO_SECUNDARIO);
    p.textSize(12);
    p.textAlign(PConstants.CENTER, PConstants.CENTER);
    p.text("Lance", x + 31, y + 84);
    p.text("Brancas", x + 111, y + 84);
    p.text("Pretas", x + 217, y + 84);

    float areaTopo = y + TOPO_LISTA;
    float areaBase = y + h - ALTURA_RODAPE;
    p.clip(x, areaTopo, w, areaBase - areaTopo);
    int quantidadeRodadas = (totalLances + 1) / 2;
    int ultimoIndice = jogo.getIndexUltimoMeioLance();
    int selecionado = tabuleiro.getIndexMeioLanceVisualizado();
    for (int rodada = 0; rodada < quantidadeRodadas; rodada++) {
      float linhaY = areaTopo + rodada * ALTURA_LINHA - deslocamento;
      MeioLanceHistorico branco = jogo.getMeioLance(rodada * 2);
      MeioLanceHistorico preto = jogo.getMeioLance(rodada * 2 + 1);
      desenharCelula(p, rodada * 2, branco, linhaY, x + 55, 82, selecionado, ultimoIndice);
      desenharCelula(p, rodada * 2 + 1, preto, linhaY, x + 161, 82, selecionado, ultimoIndice);
      p.fill(TEXTO_SECUNDARIO);
      p.textSize(13);
      p.textAlign(PConstants.CENTER, PConstants.CENTER);
      p.text(Integer.toString(rodada + 1), x + 31, linhaY + ALTURA_LINHA / 2);
    }
    p.noClip();

    p.fill(tabuleiro.estaVisualizandoHistorico() ? new Color(83, 105, 130).getRGB() : FUNDO_LINHA);
    p.rect(x + 12, y + h - 42, w - 24, 32, 5);
    p.fill(TEXTO);
    p.textSize(13);
    p.textAlign(PConstants.CENTER, PConstants.CENTER);
    p.text(tabuleiro.estaVisualizandoHistorico() ? "Voltar à posição atual" : "Partida na posição atual",
            x + w / 2, y + h - 26);
  }

  private void desenharCelula(PApplet p, int indice, MeioLanceHistorico meioLance, float linhaY,
                              float celulaX, float celulaW, int selecionado, int ultimoIndice) {
    if (meioLance == null) return;
    int cor = indice == selecionado ? FUNDO_SELECIONADO
            : indice == ultimoIndice ? FUNDO_ULTIMO : FUNDO_LINHA;
    p.fill(cor);
    p.rect(celulaX, linhaY + 2, celulaW, ALTURA_LINHA - 4, 4);
    p.fill(TEXTO);
    p.textSize(15);
    p.textAlign(PConstants.CENTER, PConstants.CENTER);
    p.text(meioLance.getLanceRealizado().getNotacao(), celulaX + celulaW / 2,
            linhaY + ALTURA_LINHA / 2);
  }

  private float maxDeslocamento(int totalLances) {
    float alturaVisivel = h - TOPO_LISTA - ALTURA_RODAPE;
    return Math.max(0, ((totalLances + 1) / 2) * ALTURA_LINHA - alturaVisivel);
  }

  @Override
  public void mouseClicked(PApplet p) {
    if (jogo.getEstadoPartida() != EstadoPartida.AGUARDANDO_PROMOCAO) {
      if (p.mouseX < x || p.mouseX >= x + w || p.mouseY < y || p.mouseY >= y + h) return;
      if (p.mouseY >= y + h - ALTURA_RODAPE) {
        tabuleiro.sairVisualizacaoHistorica();
        return;
      }
      if (p.mouseY < y + TOPO_LISTA || p.mouseY >= y + h - ALTURA_RODAPE) return;

      float posicaoNaLista = p.mouseY - y - TOPO_LISTA + deslocamento;
      int rodada = (int) (posicaoNaLista / ALTURA_LINHA);
      float posicaoNaLinha = posicaoNaLista % ALTURA_LINHA;
      int indice;
      if (p.mouseX >= x + 55 && p.mouseX < x + 137) {
        indice = rodada * 2;
      } else if (p.mouseX >= x + 161 && p.mouseX < x + 243) {
        indice = rodada * 2 + 1;
      } else {
        return;
      }
      if (posicaoNaLinha >= 0 && indice < jogo.getTotalMeiosLances()) {
        tabuleiro.visualizarLance(indice);
      }
    }
  }

  public void mouseWheel(MouseEvent event) {
    if (event.getX() < x || event.getX() >= x + w || event.getY() < y + TOPO_LISTA
            || event.getY() >= y + h - ALTURA_RODAPE) return;
    deslocamento = PApplet.constrain(deslocamento + event.getCount() * ALTURA_LINHA,
            0, maxDeslocamento(jogo.getTotalMeiosLances()));
  }
}
