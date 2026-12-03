package com.xadrez.engine.lances;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.enums.TipoRoque;
import com.xadrez.engine.enums.TipoXeque;
import com.xadrez.engine.records.InfoTabuleiroEHistorico;
import com.xadrez.engine.utilitarios.Utils;

public class LanceRealizado {
  private final TipoPeca peca;
  private final TipoPeca pecaCapturada;
  private final Coordenada coordOrigem;
  private final Coordenada coordDestino;
  private final boolean informarColuna;
  private final boolean informarLinha;
  private final TipoXeque tipoXeque;
  private final boolean passant;
  private final TipoPeca promocao;
  private final TipoRoque tipoRoque;
  private final String notacao;

  public LanceRealizado(InfoTabuleiroEHistorico infoTabuleiro, TipoXeque tipoXeque, TipoPeca promocao) {
    this.peca = infoTabuleiro.peca();
    this.pecaCapturada = infoTabuleiro.pecaCapturada();
    this.coordOrigem = infoTabuleiro.coordOrigem();
    this.coordDestino = infoTabuleiro.coordDestino();
    this.informarColuna = infoTabuleiro.informarColuna();
    this.informarLinha = infoTabuleiro.informarLinha();
    this.passant = infoTabuleiro.passant();
    this.tipoRoque = infoTabuleiro.tipoRoque();
    this.tipoXeque = tipoXeque;
    this.promocao = promocao;
    this.notacao = this.notacao();
  }

  public String getNotacao() {
    return notacao;
  }

  public Coordenada getCoordOrigem() {
    return coordOrigem;
  }

  public Coordenada getCoordDestino() {
    return coordDestino;
  }

  private String notacao() {
    String notacao = "";

    if (this.tipoRoque != null) {
      return this.tipoRoque == TipoRoque.MAIOR ? "O-O-O" : "O-O";
    }

    if (this.peca != TipoPeca.PEAO) {
      notacao += Utils.charParaTipoPeca(peca);
    }

    if (this.informarColuna) {
      notacao += this.coordOrigem.getColunaNotacao();
    }

    if (this.informarLinha) {
      notacao += this.coordOrigem.getLinhaNotacao();
    }

    if (pecaCapturada != null) {
      if (peca == TipoPeca.PEAO) {
        notacao += coordOrigem.getColunaNotacao();
      }
      notacao += "x";
    }

    if (passant) {
      notacao += coordOrigem.getColunaNotacao();
      notacao += "x";
    }

    notacao += coordDestino.getNotacao();

    if (this.promocao != null) {
      notacao += "=" + Utils.charParaTipoPeca(promocao);
    }

    if (tipoXeque != null) {
      notacao += tipoXeque == TipoXeque.XEQUE ? "+" : "#";
    }

    if (passant) {
      notacao += " e.p.";
    }

    return notacao;
  }

}
