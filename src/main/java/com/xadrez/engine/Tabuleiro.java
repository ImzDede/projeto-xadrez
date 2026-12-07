package com.xadrez.engine;

import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.enums.TipoRoque;
import com.xadrez.engine.pecas.*;
import com.xadrez.engine.records.InfoTabuleiroEHistorico;
import com.xadrez.engine.records.InformarColunaLinha;
import com.xadrez.engine.records.MatrizTabuleiroReis;
import com.xadrez.engine.records.PecaTipoCor;
import com.xadrez.engine.utilitarios.Utils;
import java.util.ArrayList;

public class Tabuleiro {
  private Peca[][] matriz;
  private Rei reiBranco;
  private Rei reiPreto;
  private Coordenada passant;

  public Tabuleiro(PecaTipoCor[][] matrizPecasTipoCor, boolean[][] direitosRoque, Coordenada passant) {
    MatrizTabuleiroReis matrizTabuleiroReis = matrizPecasTipoCorParaMatrizTabuleiroReis(matrizPecasTipoCor);
    this.matriz = matrizTabuleiroReis.matrizPecas();
    this.reiBranco = matrizTabuleiroReis.reiBranco();
    this.reiPreto = matrizTabuleiroReis.reiPreto();
    reiBranco.setRoqueMaior(direitosRoque[CorPeca.BRANCO.ordinal()][TipoRoque.MAIOR.ordinal()]);
    reiBranco.setRoqueMenor(direitosRoque[CorPeca.BRANCO.ordinal()][TipoRoque.MENOR.ordinal()]);
    reiPreto.setRoqueMaior(direitosRoque[CorPeca.PRETO.ordinal()][TipoRoque.MAIOR.ordinal()]);
    reiPreto.setRoqueMenor(direitosRoque[CorPeca.PRETO.ordinal()][TipoRoque.MENOR.ordinal()]);
    this.passant = passant;
  }

  private Tabuleiro(boolean vazio) {
    this.matriz = new Peca[8][8];
  }

  private MatrizTabuleiroReis matrizPecasTipoCorParaMatrizTabuleiroReis(PecaTipoCor[][] matrizPecasTipoCor) {
    Peca[][] matriz = new Peca[8][8];
    Rei reiBranco = null;
    Rei reiPreto = null;
    for (int i = 0; i < matrizPecasTipoCor.length; i++) {
      for (int j = 0; j < matrizPecasTipoCor[i].length; j++) {
        if (matrizPecasTipoCor[i][j] != null) {
          PecaTipoCor tipoCor = matrizPecasTipoCor[i][j];
          matriz[i][j] = Utils.criarPeca(tipoCor.tipoPeca(), tipoCor.corPeca(), new Coordenada(i, j), this);
          if (tipoCor.tipoPeca() == TipoPeca.REI) {
            if (tipoCor.corPeca() == CorPeca.BRANCO) {
              if (reiBranco == null) {
                reiBranco = (Rei) matriz[i][j];
              } else {
                throw new IllegalStateException("Não é possível cadastrar dois reis de mesma cor");
              }
            } else {
              if (reiPreto == null) {
                reiPreto = (Rei) matriz[i][j];
              } else {
                throw new IllegalStateException("Não é possível cadastrar dois reis de mesma cor");
              }
            }
          }
        } else {
          matriz[i][j] = null;
        }
      }
    }

    if (reiBranco == null || reiPreto == null) {
      throw new IllegalStateException("Não é possível gerar um tabuleiro sem Reis");
    }

    return new MatrizTabuleiroReis(matriz, reiBranco, reiPreto);
  }

  public Peca[][] getMatriz() {
    return matriz;
  }

  public Coordenada getPassant() {
    return passant;
  }

  public Rei getRei(CorPeca cor) {
    return cor == CorPeca.PRETO ? reiPreto : reiBranco;
  }

  public boolean estaEmXeque(CorPeca cor) {
    Rei rei = this.getRei(cor);
    ArrayList<Coordenada> lancesPseudoValidos = this.todosLancesPseudoValidos(Utils.corInversa(cor));
    for (Coordenada c : lancesPseudoValidos) {
      if (Utils.coordenadasIguais(c, rei.getCoordenada())) {
        return true;
      }
    }
    return false;
  }

  public ArrayList<Coordenada> todosLancesPseudoValidos(CorPeca cor) {
    ArrayList<Peca> pecas = this.pecasPorCor(cor);
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    for (Peca peca : pecas) {
      lances.addAll(peca.lancesPseudoValidos());
    }
    return lances;
  }

  public ArrayList<Coordenada> todosLancesValidos(CorPeca cor) {
    ArrayList<Peca> pecas = this.pecasPorCor(cor);
    return this.todosLancesValidos(pecas);
  }

  public ArrayList<Coordenada> todosLancesValidos(ArrayList<Peca> pecas) {
    ArrayList<Coordenada> lances = new ArrayList<Coordenada>();
    for (Peca peca : pecas) {
      lances.addAll(peca.lancesValidos());
    }
    return lances;
  }

  public ArrayList<Peca> pecasPorCor(CorPeca cor) {
    ArrayList<Peca> pecas = new ArrayList<>();

    for (Peca[] coluna : matriz) {
      for (Peca p : coluna) {
        if (p != null && p.getCor() == cor) {
          pecas.add(p);
        }
      }
    }

    return pecas;
  }

  public Peca getPeca(int x, int y) {
    return matriz[x][y];
  }

  public Peca getPeca(Coordenada coordenada) {
    return matriz[coordenada.getX()][coordenada.getY()];
  }

  public void simularMovimento(Peca p, Coordenada cDestino) {
    this.matriz[p.getCoordenada().getX()][p.getCoordenada().getY()] = null;
    this.matriz[cDestino.getX()][cDestino.getY()] = p;
    p.setCoordenada(new Coordenada(cDestino.getX(), cDestino.getY()));
    this.comerPeaoEnPassant(p, cDestino);
  }

  public InfoTabuleiroEHistorico moverPeca(Peca p, Coordenada cDestino) {
    Coordenada cOrigem = new Coordenada(p.getCoordenada().getX(), p.getCoordenada().getY());
    InformarColunaLinha cL = checarAmbiguidade(p, cOrigem, cDestino);
    Peca pecaCapturada = this.matriz[cDestino.getX()][cDestino.getY()];
    this.matriz[p.getCoordenada().getX()][p.getCoordenada().getY()] = null;
    this.matriz[cDestino.getX()][cDestino.getY()] = p;
    p.setCoordenada(cDestino);

    TipoRoque tipoRoque = this.moverTorreRoque(p, cOrigem, cDestino);
    this.atualizarDireitoRoque(p, cOrigem, pecaCapturada, cDestino);
    boolean passant = this.comerPeaoEnPassant(p, cDestino);
    this.cadastrarPassant(p, cOrigem, cDestino);

    TipoPeca tipoPecaCapturada = null;
    if (passant) {
      tipoPecaCapturada = TipoPeca.PEAO;
    } else if (pecaCapturada != null) {
      tipoPecaCapturada = pecaCapturada.getTipoPeca();
    }

    return new InfoTabuleiroEHistorico(p.getTipoPeca(), cOrigem, tipoPecaCapturada, cDestino, cL.informarColuna(), cL.informarLinha(), passant, tipoRoque);
  }

  private InformarColunaLinha checarAmbiguidade(Peca pecaMovimentada, Coordenada cOrigem, Coordenada cDestino) {
    ArrayList<Peca> pecas = this.pecasPorCor(pecaMovimentada.getCor());
    boolean informarColuna = false;
    boolean informarLinha = false;
    ArrayList<Peca> pecasDestinoIgual = new ArrayList<>();
    for (Peca p : pecas) {
      if (p.getTipoPeca() == pecaMovimentada.getTipoPeca() && p != pecaMovimentada) {
        ArrayList<Coordenada> lances = p.lancesValidos();
        for (Coordenada c : lances) {
          if (Utils.coordenadasIguais(c, cDestino)) {
            pecasDestinoIgual.add(p);
          }
        }
      }
    }


    if (!pecasDestinoIgual.isEmpty()) {
      boolean colunaIgual = false;
      boolean linhaIgual = false;
      for (Peca p : pecasDestinoIgual) {
        Coordenada c = p.getCoordenada();
        if (c.getX() == cOrigem.getX()) {
          colunaIgual = true;
        }

        if (c.getY() == cOrigem.getY()) {
          linhaIgual = true;
        }
      }

      if (colunaIgual) {
        informarLinha = true;
        if (linhaIgual) {
          informarColuna = true;
        }
      } else {
        informarColuna = true;
      }
    }

    return new InformarColunaLinha(informarColuna, informarLinha);
  }

  private void atualizarDireitoRoque(Peca pMovimentada, Coordenada cOrigem, Peca pCapturada, Coordenada cDestino) {
    if (pMovimentada instanceof Rei rei) {
      if (rei.getRoqueMaior() || rei.getRoqueMenor()) {
        rei.setRoqueMenor(false);
        rei.setRoqueMaior(false);
      }
    }

    this.auxiliarAtualizarDireitoRoqueTorre(pMovimentada, cOrigem);
    if (pCapturada != null) {
      this.auxiliarAtualizarDireitoRoqueTorre(pCapturada, cDestino);
    }
  }

  private void auxiliarAtualizarDireitoRoqueTorre(Peca p, Coordenada c) {
    if (p instanceof Torre torre) {
      CorPeca cor = torre.getCor();
      Rei rei = getRei(cor);
      if (rei.getRoqueMaior()) {
        Coordenada cInicialRoqueMaior = cor == CorPeca.PRETO ? new Coordenada(0, 0) : new Coordenada(0, 7);
        if (Utils.coordenadasIguais(cInicialRoqueMaior, c)) {
          rei.setRoqueMaior(false);
        }
      }

      if (rei.getRoqueMenor()) {
        Coordenada cInicialRoqueMenor = cor == CorPeca.PRETO ? new Coordenada(7, 0) : new Coordenada(7, 7);
        if (Utils.coordenadasIguais(cInicialRoqueMenor, c)) {
          rei.setRoqueMenor(false);
        }
      }
    }
  }

  private TipoRoque moverTorreRoque(Peca p, Coordenada cOrigem, Coordenada cDestino) {
    if (p instanceof Rei rei) {
      int y = rei.getCor() == CorPeca.PRETO ? 0 : 7;
      if (Utils.coordenadasIguais(cOrigem, new Coordenada(4, y))) {
        if (rei.getRoqueMaior() && Utils.coordenadasIguais(cDestino, new Coordenada(2, y))) {
          Peca torre = this.getPeca(0, y);
          this.matriz[0][y] = null;
          this.matriz[3][y] = torre;
          torre.setCoordenada(3, y);
          return TipoRoque.MAIOR;
        }

        if (rei.getRoqueMenor() && Utils.coordenadasIguais(cDestino, new Coordenada(6, y))) {
          Peca torre = this.getPeca(7, y);
          this.matriz[7][y] = null;
          this.matriz[5][y] = torre;
          torre.setCoordenada(5, y);
          return TipoRoque.MENOR;
        }
      }
    }
    return null;
  }

  private boolean comerPeaoEnPassant(Peca p, Coordenada cDestino) {
    if (this.passant != null && p instanceof Peao peao) {
      if (Utils.coordenadasIguais(cDestino, this.passant)) {
        int direcao = peao.getDirecao();
        this.matriz[cDestino.getX()][cDestino.getY() - direcao] = null;
        return true;
      }
    }
    return false;
  }

  private void cadastrarPassant(Peca p, Coordenada cOrigem, Coordenada cDestino) {
    if (p instanceof Peao peao) {
      int direcao = peao.getDirecao();
      if (cOrigem.getY() == peao.getYInicial() && cOrigem.getY() + 2 * direcao == cDestino.getY()) {
        this.passant = new Coordenada(cOrigem.getX(), cOrigem.getY() + direcao);
      } else {
        this.passant = null;
      }
    } else {
      this.passant = null;
    }
  }

  private Peca copiarPeca(Peca peca, Tabuleiro destino) {
    Coordenada coordenada = new Coordenada(
            peca.getCoordenada().getX(),
            peca.getCoordenada().getY()
    );

    Peca copia = Utils.criarPeca(peca.getTipoPeca(), peca.getCor(), coordenada, destino);

    if (peca instanceof Rei reiOriginal && copia instanceof Rei reiCopia) {
      reiCopia.setRoqueMaior(reiOriginal.getRoqueMaior());
      reiCopia.setRoqueMenor(reiOriginal.getRoqueMenor());
    }

    return copia;
  }

  public Tabuleiro copiar() {
    Tabuleiro copia = new Tabuleiro(true);

    for (int x = 0; x < 8; x++) {
      for (int y = 0; y < 8; y++) {
        Peca peca = this.matriz[x][y];
        if (peca == null) {
          continue;
        }

        Peca pecaCopia = copiarPeca(peca, copia);
        copia.matriz[x][y] = pecaCopia;

        if (pecaCopia instanceof Rei rei) {
          if (rei.getCor() == CorPeca.BRANCO) {
            copia.reiBranco = rei;
          } else {
            copia.reiPreto = rei;
          }
        }
      }
    }

    if (this.passant != null) {
      copia.passant = new Coordenada(this.passant.getX(), this.passant.getY());
    }

    return copia;
  }

}
