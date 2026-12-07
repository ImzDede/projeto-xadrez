package com.xadrez.engine.pecas;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.Tabuleiro;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.utilitarios.Utils;

import java.util.ArrayList;

public class Cavalo extends Peca {

  public Cavalo(CorPeca cor, Coordenada coordenada, Tabuleiro tabuleiro) {
    super(cor, coordenada, tabuleiro);
  }

  @Override
  public int getPontuacao() {
    return 3;
  }

  @Override
  public TipoPeca getTipoPeca() {
    return TipoPeca.CAVALO;
  }

  private ArrayList<Coordenada> lancesPadrao() {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    int[][] fatorAoRedor = {
            {1, 2},
            {2, 1},
            {-1, 2},
            {2, -1},
            {1, -2},
            {-2, 1},
            {-1, -2},
            {-2, -1},
    };

    for (int[] f : fatorAoRedor) {
      int x = this.getCoordenada().getX() + f[0];
      int y = this.getCoordenada().getY() + f[1];
      if (Utils.dentroTabuleiro(x, y)) {
        if (this.tabuleiro.getPeca(x, y) == null || this.tabuleiro.getPeca(x, y).getCor() != this.getCor()) {
          lances.add(new Coordenada(x, y));
        }
      }
    }

    return lances;

  };

  //TO-DO
  private ArrayList<Coordenada> lancesRoque() {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    return lances;
  }

  @Override
  public ArrayList<Coordenada> lancesPseudoValidos() {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    lances.addAll(this.lancesPadrao());
    lances.addAll(this.lancesRoque());

    return lances;
  }
}
