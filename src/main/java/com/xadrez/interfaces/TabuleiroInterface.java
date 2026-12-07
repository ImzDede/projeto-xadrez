package com.xadrez.interfaces;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.Jogo;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.EstadoPartida;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.lances.LanceRealizado;
import com.xadrez.engine.lances.MeioLanceHistorico;
import com.xadrez.engine.pecas.Peca;
import com.xadrez.engine.records.PecaTipoCor;
import com.xadrez.engine.utilitarios.Utils;
import processing.core.PApplet;
import processing.core.PConstants;
import processing.core.PImage;

import java.util.ArrayList;

public class TabuleiroInterface extends ElementoDeInterface {
  private final Jogo jogo;
  private final PImage[][] imagensPecas;
  private Peca pecaSelecionada;
  private ArrayList<Coordenada> coordenadasLancesValidosSelecionados;
  private PromocaoInterface promocaoInterface;
  private boolean mostrarUltimoLance;
  private boolean mostrarPossiveisLances;
  private int indexMeioLanceVisualizado;
  private MeioLanceHistorico meioLanceVisualizado;
  private ResultadoPartidaInterface resultadoPartidaInterface;

  public TabuleiroInterface(float x, float y, float tamanho, Jogo jogo) {
    super(x, y, tamanho);
    this.jogo = jogo;
    imagensPecas = new PImage[CorPeca.values().length][TipoPeca.values().length];
    promocaoInterface = null;
    mostrarUltimoLance = true;
    mostrarPossiveisLances = true;
    indexMeioLanceVisualizado = -1;
    meioLanceVisualizado = null;
    resultadoPartidaInterface = null;
  }

  public void carregarImagens(PApplet p) {
    this.imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.PEAO.ordinal()] = p.loadImage("assets/bPeao.png");
    this.imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.CAVALO.ordinal()] = p.loadImage("assets/bCavalo.png");
    this.imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.BISPO.ordinal()] = p.loadImage("assets/bBispo.png");
    this.imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.TORRE.ordinal()] = p.loadImage("assets/bTorre.png");
    this.imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.DAMA.ordinal()] = p.loadImage("assets/bDama.png");
    this.imagensPecas[CorPeca.BRANCO.ordinal()][TipoPeca.REI.ordinal()] = p.loadImage("assets/bRei.png");

    this.imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.PEAO.ordinal()] = p.loadImage("assets/pPeao.png");
    this.imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.CAVALO.ordinal()] = p.loadImage("assets/pCavalo.png");
    this.imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.BISPO.ordinal()] = p.loadImage("assets/pBispo.png");
    this.imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.TORRE.ordinal()] = p.loadImage("assets/pTorre.png");
    this.imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.DAMA.ordinal()] = p.loadImage("assets/pDama.png");
    this.imagensPecas[CorPeca.PRETO.ordinal()][TipoPeca.REI.ordinal()] = p.loadImage("assets/pRei.png");
  }

  public void voltarLance() {
    if (jogo.getIndexUltimoMeioLance() < 0) {
      return;
    }
    if (indexMeioLanceVisualizado == -1) {
      visualizarLance(jogo.getIndexUltimoMeioLance() - 1);
    } else {
      if (indexMeioLanceVisualizado > 0) {
        visualizarLance(indexMeioLanceVisualizado - 1);
      }
    }
  }

  public void passarLance() {
    if (indexMeioLanceVisualizado == -1) {
      return;
    } else {
      int indexUltimoMeioLance = jogo.getIndexUltimoMeioLance();
      this.indexMeioLanceVisualizado++;
      if (this.indexMeioLanceVisualizado >= indexUltimoMeioLance) {
        sairVisualizacaoHistorica();
      } else {
        visualizarLance(indexMeioLanceVisualizado);
      }
    }
  }

  public void visualizarLance(int index) {
    if (index < 0 || index > jogo.getIndexUltimoMeioLance()) {
      return;
    }
    indexMeioLanceVisualizado = index;
    meioLanceVisualizado = jogo.getMeioLance(index);
    limparSelecao();
  }

  public void sairVisualizacaoHistorica() {
    indexMeioLanceVisualizado = -1;
    meioLanceVisualizado = null;
    limparSelecao();
  }

  public void limparParaNovaPartida() {
    sairVisualizacaoHistorica();
    promocaoInterface = null;
  }

  private void limparSelecao() {
    pecaSelecionada = null;
    coordenadasLancesValidosSelecionados = null;
  }

  public int getIndexMeioLanceVisualizado() {
    return indexMeioLanceVisualizado;
  }

  public boolean estaVisualizandoHistorico() {
    return meioLanceVisualizado != null;
  }

  public boolean getMostrarUltimoLance() {
    return mostrarUltimoLance;
  }

  public void setMostrarUltimoLance(boolean mostrarUltimoLance) {
    this.mostrarUltimoLance = mostrarUltimoLance;
  }

  public boolean getMostrarPossiveisLances() {
    return mostrarPossiveisLances;
  }

  public void setMostrarPossiveisLances(boolean mostrarPossiveisLances) {
    this.mostrarPossiveisLances = mostrarPossiveisLances;
  }

  private void desenharLetrasNumeros(PApplet p) {
    String abc = "abcdefgh";
    p.textSize(this.w / 40);
    float tq = this.w / 8f;
    for (int i = 0; i < 8; i++) {
      int corLetras;
      int corNumeros;
      if (i % 2 == 0) {
        corLetras = Cores.PRINCIPAL_CLARO.getRGB();
        corNumeros = Cores.PRINCIPAL_ESCURO.getRGB();
      } else {
        corLetras = Cores.PRINCIPAL_ESCURO.getRGB();
        corNumeros = Cores.PRINCIPAL_CLARO.getRGB();
      }
      p.textAlign(PConstants.RIGHT, PConstants.BOTTOM);
      p.fill(corLetras);
      p.text(abc.charAt(i), tq + tq * i - 2 + this.x, this.w - 2 + this.y);

      p.textAlign(PConstants.LEFT, PConstants.TOP);
      p.fill(corNumeros);
      p.text(8 - i, this.x + 2, tq * i + 2 + this.y);

    }
  }

  private Coordenada coordenadaHover(PApplet p) {
    float tamanhoQuadrado = this.w / 8f;
    int x = (int) Math.floor((p.mouseX - this.x) / tamanhoQuadrado);
    int y = (int) Math.floor((p.mouseY - this.y) / tamanhoQuadrado);
    return new Coordenada(x, y);
  }

  private record DimensoesQuadrado(float x, float y, float t) {
  }

  private DimensoesQuadrado getDimensoesQuadrado(int x, int y) {
    float tq = this.w / 8f;
    return new DimensoesQuadrado(this.x + tq * x, this.y + tq * y, tq);
  }

  private DimensoesQuadrado getDimensoesQuadrado(Coordenada c) {
    return getDimensoesQuadrado(c.getX(), c.getY());
  }

  private void desenharQuadrados(PApplet p) {
    for (int i = 0; i < 8; i++) {
      for (int j = 0; j < 8; j++) {
        int cor = (i + j) % 2 == 0 ? Cores.PRINCIPAL_CLARO.getRGB() : Cores.PRINCIPAL_ESCURO.getRGB();
        p.fill(cor);
        DimensoesQuadrado q = getDimensoesQuadrado(i, j);
        p.rect(q.x, q.y, q.t, q.t);
      }
    }
  }

  private void desenharQuadradosHover(PApplet p) {
    Coordenada c = coordenadaHover(p);
    if (Utils.dentroTabuleiro(c)) {
      p.fill(Cores.HOVER.getRGB());
      DimensoesQuadrado q = getDimensoesQuadrado(c);
      p.rect(q.x, q.y, q.t, q.t);
    }
  }

  private void desenharPecas(PApplet p) {
    if (this.meioLanceVisualizado == null) {
      Peca[][] matriz = this.jogo.getTabuleiro().getMatriz();
      for (Peca[] l : matriz) {
        for (Peca peca : l) {
          if (peca != null) {
            DimensoesQuadrado q = getDimensoesQuadrado(peca.getCoordenada());
            p.image(this.imagensPecas[peca.getCor().ordinal()][peca.getTipoPeca().ordinal()], q.x + 0.1f * q.t, q.y + 0.1f * q.t, q.t * 0.8f, q.t * 0.8f);
          }
        }
      }
    } else {
      PecaTipoCor[][] matriz = meioLanceVisualizado.getInstanteDoJogo().getMatrizPecas();
      for (int x = 0; x < 8; x++) {
        for (int y = 0; y < 8; y++) {
          PecaTipoCor peca = matriz[x][y];
          if (peca != null) {
            DimensoesQuadrado q = getDimensoesQuadrado(x, y);
            p.image(this.imagensPecas[peca.corPeca().ordinal()][peca.tipoPeca().ordinal()], q.x + 0.1f * q.t, q.y + 0.1f * q.t, q.t * 0.8f, q.t * 0.8f);
          }
        }
      }
    }
  }

  private void selecionarDesselecionarPeca(PApplet p) {
    Coordenada c = coordenadaHover(p);
    if (Utils.dentroTabuleiro(c)) {
      Peca peca = this.jogo.getTabuleiro().getPeca(c);
      if (peca == null || peca == pecaSelecionada || peca.getCor() != jogo.getJogadorDaVez()) {
        this.pecaSelecionada = null;
        this.coordenadasLancesValidosSelecionados = null;
      } else if (peca.getCor() == this.jogo.getJogadorDaVez()) {
        this.pecaSelecionada = peca;
        this.coordenadasLancesValidosSelecionados = peca.lancesValidos();
      }
    }
  }

  private void desenharLancesValidos(PApplet p) {
    if (this.pecaSelecionada != null) {
      for (Coordenada coord : this.coordenadasLancesValidosSelecionados) {
        DimensoesQuadrado q = getDimensoesQuadrado(coord);
        p.fill(Cores.POSSIVEL_LANCE_FUNDO.getRGB());
        p.rect(q.x, q.y, q.t, q.t);
        p.fill(Cores.POSSIVEL_LANCE_DETALHE.getRGB());
        if (this.jogo.getTabuleiro().getPeca(coord) == null) {
          p.circle(q.x + q.t / 2, q.y + q.t / 2, q.t / 3);
        } else {
          p.stroke(Cores.POSSIVEL_LANCE_DETALHE.getRGB());
          p.strokeWeight(q.t / 12);
          p.noFill();
          p.circle(q.x + q.t / 2, q.y + q.t / 2, q.t * 0.8f);
          p.noStroke();
        }
      }
    }
  }

  private void desenharMarcacaoSelecionado(PApplet p) {
    if (this.pecaSelecionada != null) {
      Coordenada c = this.pecaSelecionada.getCoordenada();
      DimensoesQuadrado q = getDimensoesQuadrado(c);
      p.fill(Cores.MARCADO.getRGB());
      p.rect(q.x, q.y, q.t, q.t);
    }
  }

  private void desenharUltimoMeioLance(PApplet p) {
    MeioLanceHistorico meioLance;
    if (this.meioLanceVisualizado == null) {
      meioLance = jogo.getUltimoMeioLance();
      if (meioLance == null) {
        return;
      }
    } else {
      meioLance = this.meioLanceVisualizado;
    }
    LanceRealizado lance = meioLance.getLanceRealizado();
    Coordenada cOrigem = lance.getCoordOrigem();
    Coordenada cDestino = lance.getCoordDestino();
    DimensoesQuadrado q1 = getDimensoesQuadrado(cOrigem);
    DimensoesQuadrado q2 = getDimensoesQuadrado(cDestino);
    p.fill(Cores.MARCADO.getRGB());
    p.rect(q1.x, q1.y, q1.t, q1.t);
    p.rect(q2.x, q2.y, q2.t, q2.t);
  }

  private void moverPeca(PApplet p) {
    Peca peca = this.pecaSelecionada;
    if (peca != null) {
      Coordenada coordHover = coordenadaHover(p);
      if (Utils.dentroTabuleiro(coordHover)) {
        ArrayList<Coordenada> coordenadasValidas = this.coordenadasLancesValidosSelecionados;
        boolean lanceValido = coordenadasValidas.stream().anyMatch(c -> Utils.coordenadasIguais(c, coordHover));
        if (lanceValido) {
          this.jogo.realizarJogada(peca, coordHover);
          if (jogo.getEstadoPartida() == EstadoPartida.AGUARDANDO_PROMOCAO) {
            criarPromocaoInterface(jogo.getCoordenadaPromocao(), jogo.getCorPromocao());
          }
          this.pecaSelecionada = null;
          this.coordenadasLancesValidosSelecionados = null;
        }
      }
    }
  }

  private void criarPromocaoInterface(Coordenada c, CorPeca cor) {
    DimensoesQuadrado q = getDimensoesQuadrado(c);
    this.promocaoInterface = new PromocaoInterface(q.x, q.y, q.t, cor, jogo, imagensPecas, this);
  }

  public void removerPromocaoInterface() {
    this.promocaoInterface = null;
  }

  public void removerResultadoPartidaInterface() {
    this.resultadoPartidaInterface = null;
  }

  public void verificarECriarResultadoPartidaInterface() {
    if (jogo.getEstadoPartida() != EstadoPartida.EM_CURSO && jogo.getEstadoPartida() != EstadoPartida.AGUARDANDO_PROMOCAO) {
      resultadoPartidaInterface = new ResultadoPartidaInterface(0, 0, 600, jogo, this);
    }
  }

  @Override
  public void draw(PApplet p) {
    desenharQuadrados(p);
    desenharLetrasNumeros(p);
    if (this.jogo.getEstadoPartida() == EstadoPartida.EM_CURSO && this.meioLanceVisualizado == null) {
      desenharQuadradosHover(p);
    }
    if (this.mostrarUltimoLance) {
      desenharUltimoMeioLance(p);
    }
    desenharMarcacaoSelecionado(p);
    desenharPecas(p);
    if (mostrarPossiveisLances) {
      desenharLancesValidos(p);
    }


    if (this.promocaoInterface != null) {
      this.promocaoInterface.draw(p);
    }

    if (this.resultadoPartidaInterface != null) {
      this.resultadoPartidaInterface.draw(p);
    }
  }

  @Override
  public void mouseClicked(PApplet p) {
    if (this.jogo.getEstadoPartida() == EstadoPartida.AGUARDANDO_PROMOCAO && this.promocaoInterface != null && this.meioLanceVisualizado == null) {
      this.promocaoInterface.mouseClicked(p);
      return;
    }

    if (this.resultadoPartidaInterface != null) {
      resultadoPartidaInterface.mouseClicked(p);
      return;
    }

    if (this.jogo.getEstadoPartida() == EstadoPartida.EM_CURSO && this.meioLanceVisualizado == null) {
      this.moverPeca(p);
      this.selecionarDesselecionarPeca(p);
      this.verificarECriarResultadoPartidaInterface();
    }

  }
}
