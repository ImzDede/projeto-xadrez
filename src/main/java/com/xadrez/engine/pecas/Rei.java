package com.xadrez.engine.pecas;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.Tabuleiro;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.utilitarios.Utils;

import java.util.ArrayList;

public class Rei extends Peca {
  private boolean roqueMaior;
  private boolean roqueMenor;

  public Rei(CorPeca cor, Coordenada coordenada, Tabuleiro tabuleiro) {
    super(cor, coordenada, tabuleiro);
    roqueMaior = true;
    roqueMenor = true;
  }

  @Override
  public int getPontuacao() {
    return 0;
  }

  @Override
  public TipoPeca getTipoPeca() {
    return TipoPeca.REI;
  }

  public boolean getRoqueMaior() {
    return roqueMaior;
  }

  public boolean getRoqueMenor() {
    return roqueMenor;
  }

  public void setRoqueMaior(boolean roqueMaior) {
    this.roqueMaior = roqueMaior;
  }

  public void setRoqueMenor(boolean roqueMenor) {
    this.roqueMenor = roqueMenor;
  }

  private ArrayList<Coordenada> lancesPadrao() {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    int[][] fatorAoRedor = {
            {1, 0},
            {0, 1},
            {-1, 0},
            {0, -1},
            {1, -1},
            {-1, 1},
            {1, 1},
            {-1, -1},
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

  }

  private boolean coordenadasAmeacadas(Coordenada[] coordenadas) {
    for (Coordenada c : coordenadas) {
      Tabuleiro copiaTabuleiro = this.tabuleiro.copiar();
      Peca pecaCopiada = copiaTabuleiro.getPeca(this.getCoordenada());

      copiaTabuleiro.simularMovimento(pecaCopiada, c);

      if (copiaTabuleiro.estaEmXeque(this.getCor())) {
        return true;
      }

    }
    return false;
  }

  private ArrayList<Coordenada> lancesRoque() {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();

    if (!this.tabuleiro.estaEmXeque(this.getCor())) {
      if (this.roqueMaior) {
        int y = this.getCoordenada().getY();
        Peca casa1 = this.tabuleiro.getPeca(1, y);
        Peca casa2 = this.tabuleiro.getPeca(2, y);
        Peca casa3 = this.tabuleiro.getPeca(3, y);
        if (casa1 == null && casa2 == null && casa3 == null) {
          Coordenada[] coordenadas = new Coordenada[2];
          coordenadas[0] = new Coordenada(2, y);
          coordenadas[1] = new Coordenada(3, y);
          if (!this.coordenadasAmeacadas(coordenadas)) {
            lances.add(new Coordenada(2, y));
          }
        }
      }

      if (this.roqueMenor) {
        int y = this.getCoordenada().getY();
        Peca casa1 = this.tabuleiro.getPeca(5, y);
        Peca casa2 = this.tabuleiro.getPeca(6, y);
        if (casa1 == null && casa2 == null) {
          Coordenada[] coordenadas = new Coordenada[2];
          coordenadas[0] = new Coordenada(5, y);
          coordenadas[1] = new Coordenada(6, y);
          if (!this.coordenadasAmeacadas(coordenadas)) {
            lances.add(new Coordenada(6, y));
          }
        }
      }
    }

    return lances;
  }

  @Override
  public ArrayList<Coordenada> lancesPseudoValidos() {
    return new ArrayList<Coordenada>(this.lancesPadrao());
  }

  @Override
  public ArrayList<Coordenada> lancesValidos() {
    ArrayList<Coordenada> lancesValidos = super.lancesValidos();
    lancesValidos.addAll(this.lancesRoque());

    return lancesValidos;
  }
}
