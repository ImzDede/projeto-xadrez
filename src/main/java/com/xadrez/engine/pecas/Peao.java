package com.xadrez.engine.pecas;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.Tabuleiro;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.utilitarios.Utils;

import java.util.ArrayList;

public class Peao extends Peca {

  public Peao(CorPeca cor, Coordenada coordenada, Tabuleiro tabuleiro) {
    super(cor, coordenada, tabuleiro);
  }

  @Override
  public int getPontuacao() {
    return 1;
  }

  @Override
  public TipoPeca getTipoPeca() {
    return TipoPeca.PEAO;
  }

  public int getDirecao() {
    return this.getCor() == CorPeca.PRETO ? 1 : -1;
  }

  public int getYInicial() {
    return this.getCor() == CorPeca.PRETO ? 1 : 6;
  }

  private ArrayList<Coordenada> lancesAndarFrente() {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    int direcao = getDirecao();
    Coordenada cCasaFrente = new Coordenada(this.getCoordenada().getX(), this.getCoordenada().getY() + direcao);
    if (this.tabuleiro.getPeca(cCasaFrente) == null) {
      lances.add(cCasaFrente);
      int yInicial = this.getYInicial();
      if (yInicial == this.getCoordenada().getY()) {
        Coordenada cDuasCasaFrente = new Coordenada(this.getCoordenada().getX(), this.getCoordenada().getY() + direcao * 2);
        if (tabuleiro.getPeca(cDuasCasaFrente) == null) {
          lances.add(cDuasCasaFrente);
        }
      }
    }
    return lances;
  }

  private ArrayList<Coordenada> lancesComerDiagonal() {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    int direcao = getDirecao();

    Coordenada[] diagonais = new Coordenada[2];
    diagonais[0] = new Coordenada(this.getCoordenada().getX() - 1, this.getCoordenada().getY() + direcao);
    diagonais[1] = new Coordenada(this.getCoordenada().getX() + 1, this.getCoordenada().getY() + direcao);
    Coordenada passant = this.tabuleiro.getPassant();

    for (Coordenada d : diagonais) {
      if (Utils.dentroTabuleiro(d)) {
        Peca p = this.tabuleiro.getPeca(d);
        if (p != null && p.getCor() != this.getCor()) {
          lances.add(d);
        }


        if (passant != null && Utils.coordenadasIguais(passant, d)) {
          lances.add(d);
        }
      }
    }

    return lances;

  }

  @Override
  public ArrayList<Coordenada> lancesPseudoValidos() {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    lances.addAll(this.lancesAndarFrente());
    lances.addAll(this.lancesComerDiagonal());

    return lances;
  }
}
