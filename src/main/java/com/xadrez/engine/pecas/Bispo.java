package com.xadrez.engine.pecas;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.Tabuleiro;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;

import java.util.ArrayList;

public class Bispo extends Peca {

  public Bispo(CorPeca cor, Coordenada coordenada, Tabuleiro tabuleiro) {
    super(cor, coordenada, tabuleiro);
  }

  @Override
  public int getPontuacao() {
    return 3;
  }

  @Override
  public TipoPeca getTipoPeca() {
    return TipoPeca.BISPO;
  }

  @Override
  public ArrayList<Coordenada> lancesPseudoValidos() {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    lances.addAll(this.retaRecursiva(1,1, new ArrayList<Coordenada>(), this.getCoordenada()));
    lances.addAll(this.retaRecursiva(-1,1, new ArrayList<Coordenada>(), this.getCoordenada()));
    lances.addAll(this.retaRecursiva(1,-1, new ArrayList<Coordenada>(), this.getCoordenada()));
    lances.addAll(this.retaRecursiva(-1,-1, new ArrayList<Coordenada>(), this.getCoordenada()));
    return lances;
  }
}
