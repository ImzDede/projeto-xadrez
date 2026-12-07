package com.xadrez.engine.pecas;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.Tabuleiro;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.utilitarios.Utils;

import java.util.ArrayList;

public abstract class Peca {
  private final CorPeca cor;
  private Coordenada coordenada;
  protected Tabuleiro tabuleiro;

  public Peca(CorPeca cor, Coordenada coordenada, Tabuleiro tabuleiro) {
    this.cor = cor;
    this.coordenada = coordenada;
    this.tabuleiro = tabuleiro;
  }

  public abstract int getPontuacao();

  public Coordenada getCoordenada() {
    return coordenada;
  }

  public void setCoordenada(Coordenada coordenada) {
    this.coordenada = coordenada;
  }

  public void setCoordenada(int x, int y) {
    this.coordenada = new Coordenada(x, y);
  }

  public CorPeca getCor() {
    return cor;
  }

  public abstract TipoPeca getTipoPeca();

  public abstract ArrayList<Coordenada> lancesPseudoValidos();

  public ArrayList<Coordenada> lancesValidos() {
    ArrayList<Coordenada> lancesValidos = new ArrayList<Coordenada>();
    ArrayList<Coordenada> lancesPseudoValidos = this.lancesPseudoValidos();

    for (Coordenada c : lancesPseudoValidos) {
      Tabuleiro copiaTabuleiro = this.tabuleiro.copiar();
      Peca pecaCopiada = copiaTabuleiro.getPeca(this.coordenada);

      copiaTabuleiro.simularMovimento(pecaCopiada, c);

      if (!copiaTabuleiro.estaEmXeque(this.cor)) {
        lancesValidos.add(c);
      }
    }

    return lancesValidos;
  }

  protected ArrayList<Coordenada> retaRecursiva(int fatorX, int fatorY, ArrayList<Coordenada> listaCoord, Coordenada coordAnterior) {
    Coordenada proximaCoordenada = new Coordenada(coordAnterior.getX() + fatorX, coordAnterior.getY() + fatorY);

    if (!Utils.dentroTabuleiro(proximaCoordenada)) {
      return listaCoord;
    }

    Peca peca = tabuleiro.getPeca(proximaCoordenada);

    if (peca != null) {
      if (peca.getCor() != this.getCor()) {
        listaCoord.add(proximaCoordenada);
      }
      return listaCoord;
    }

    listaCoord.add(proximaCoordenada);
    return retaRecursiva(fatorX, fatorY, listaCoord, proximaCoordenada);
  }

}
