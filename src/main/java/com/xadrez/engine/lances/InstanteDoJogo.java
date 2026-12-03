package com.xadrez.engine.lances;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.Tabuleiro;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.enums.TipoRoque;
import com.xadrez.engine.pecas.Peca;
import com.xadrez.engine.pecas.Rei;
import com.xadrez.engine.records.MatrizPecaTipoCorEDireitosRoque;
import com.xadrez.engine.records.PecaTipoCor;
import com.xadrez.engine.utilitarios.Utils;

import java.util.ArrayList;

public class InstanteDoJogo {
  private final PecaTipoCor[][] matrizPecasTipoCor;
  private final CorPeca jogadorDaVez;
  private final boolean[][] direitosRoque;
  private final Coordenada passant;
  private final boolean passantPodeSerRealizado;
  private final int contadorMeioLances;
  private final int contadorLances;
  private final String codigoFen;


  public InstanteDoJogo(Peca[][] matrizTabuleiro, CorPeca jogadorDaVez, Coordenada passant, int contadorMeioLances, int contadorLances) {
    MatrizPecaTipoCorEDireitosRoque matrizPecaTipoCorEDireitosRoque = this.matrizTabuleiroParaMatrizTipoCorEDireitosRoque(matrizTabuleiro);
    this.matrizPecasTipoCor = matrizPecaTipoCorEDireitosRoque.matrizPecaTipoCor();
    this.direitosRoque = matrizPecaTipoCorEDireitosRoque.direitosRoque();
    this.jogadorDaVez = jogadorDaVez;
    this.passant = passant;
    this.contadorMeioLances = contadorMeioLances;
    this.contadorLances = contadorLances;
    this.codigoFen = "%s %s %s %s %d %d".formatted(
            getFenPecas(),
            getFenJogadorDaVez(),
            getFenDireitosRoques(),
            getFenPassant(),
            this.contadorMeioLances,
            this.contadorLances
    );
    this.passantPodeSerRealizado = this.passantPodeSerRealizado();
  }

  public InstanteDoJogo(String codigoFen) {
    if (!Utils.fenValido(codigoFen)) {
      throw new IllegalArgumentException("Fen inválido");
    }

    String[] partesFen = codigoFen.split(" ");

    this.matrizPecasTipoCor = matrizPecasTipoCorPorFen(partesFen[0]);
    this.jogadorDaVez = "w".equals(partesFen[1]) ? CorPeca.BRANCO : CorPeca.PRETO;
    this.direitosRoque = direitosRoqueFen(partesFen[2]);
    this.passant = "-".equals(partesFen[3]) ? null : new Coordenada(partesFen[3]);
    this.contadorMeioLances = Integer.parseInt(partesFen[4]);
    this.contadorLances = Integer.parseInt(partesFen[5]);
    this.codigoFen = codigoFen;
    this.passantPodeSerRealizado = this.passantPodeSerRealizado();
  }

  private boolean passantPodeSerRealizado() {
    if (this.passant == null) {
      return false;
    }

    Tabuleiro tabuleiroSimulado = new Tabuleiro(this.matrizPecasTipoCor, this.direitosRoque, this.passant);
    int yPeao = passant.getY() == 2 ? 3 : 4;
    PecaTipoCor peaoQueAvancou = this.matrizPecasTipoCor[passant.getX()][yPeao];
    if (peaoQueAvancou == null || peaoQueAvancou.tipoPeca() != TipoPeca.PEAO) {
      throw new IllegalStateException("Passant registrado, mas não confere com a peça movida");
    }
    CorPeca corPeaoQueAvancou = peaoQueAvancou.corPeca();
    Coordenada[] coords = new Coordenada[2];
    coords[0] = new Coordenada(passant.getX() - 1, yPeao);
    coords[1] = new Coordenada(passant.getX() + 1, yPeao);
    for (Coordenada c : coords) {
      if (Utils.dentroTabuleiro(c)) {
        Peca peca = tabuleiroSimulado.getMatriz()[c.getX()][c.getY()];
        if (peca != null && peca.getTipoPeca() == TipoPeca.PEAO && peca.getCor() != corPeaoQueAvancou) {
          ArrayList<Coordenada> lances = peca.lancesValidos();
          boolean lanceValido = lances.stream().anyMatch(coord -> Utils.coordenadasIguais(coord, passant));
          if (lanceValido) {
            return true;
          }
        }
      }
    }

    return false;
  }

  private MatrizPecaTipoCorEDireitosRoque matrizTabuleiroParaMatrizTipoCorEDireitosRoque(Peca[][] matrizTabuleiro) {
    PecaTipoCor[][] matrizPecaTipoCor = new PecaTipoCor[matrizTabuleiro.length][matrizTabuleiro[0].length];
    boolean[][] direitosRoque = new boolean[CorPeca.values().length][TipoRoque.values().length];
    for (int i = 0; i < matrizTabuleiro.length; i++) {
      for (int j = 0; j < matrizTabuleiro[i].length; j++) {
        Peca p = matrizTabuleiro[i][j];
        if (p != null) {
          matrizPecaTipoCor[i][j] = new PecaTipoCor(p.getTipoPeca(), p.getCor());
          if (p.getTipoPeca() == TipoPeca.REI) {
            Rei rei = (Rei) p;
            direitosRoque[rei.getCor().ordinal()][TipoRoque.MAIOR.ordinal()] = rei.getRoqueMaior();
            direitosRoque[rei.getCor().ordinal()][TipoRoque.MENOR.ordinal()] = rei.getRoqueMenor();
          }
        } else {
          matrizPecaTipoCor[i][j] = null;
        }
      }
    }
    return new MatrizPecaTipoCorEDireitosRoque(matrizPecaTipoCor, direitosRoque);
  }

  public static PecaTipoCor[][] matrizPecasTipoCorPorFen(String fenPecas) {
    PecaTipoCor[][] matriz = new PecaTipoCor[8][8];
    String[] linhas = fenPecas.split("/");
    boolean reiBrancoCadastrado = false;
    boolean reiPretoCadastrado = false;
    for (int i = 0; i < linhas.length; i++) {
      String linha = linhas[i];
      int contador = 0;
      for (char c : linha.toCharArray()) {
        if (Character.isDigit(c)) {
          contador += Character.getNumericValue(c);
        } else {
          CorPeca cor = Character.isLowerCase(c) ? CorPeca.PRETO : CorPeca.BRANCO;
          TipoPeca tipoPeca = Utils.tipoPecaParaChar(c);
          if (tipoPeca == TipoPeca.REI) {
            if (cor == CorPeca.BRANCO) {
              if (!reiBrancoCadastrado) {
                reiBrancoCadastrado = true;
              } else {
                throw new IllegalStateException("Não é possível cadastrar dois reis de mesma cor");
              }
            } else {
              if (!reiPretoCadastrado) {
                reiPretoCadastrado = true;
              } else {
                throw new IllegalStateException("Não é possível cadastrar dois reis de mesma cor");
              }
            }
          }
          PecaTipoCor peca = new PecaTipoCor(tipoPeca, cor);
          matriz[contador][i] = peca;
          contador++;
        }
      }
    }

    if (!reiBrancoCadastrado || !reiPretoCadastrado) {
      throw new IllegalStateException("Não é possível gerar um tabuleiro sem Reis");
    }


    return matriz;
  }

  private boolean[][] direitosRoqueFen(String fenDireitosRoque) {
    boolean[][] direitos = new boolean[CorPeca.values().length][TipoRoque.values().length];
    direitos[CorPeca.BRANCO.ordinal()][TipoRoque.MENOR.ordinal()] = fenDireitosRoque.indexOf('K') != -1;
    direitos[CorPeca.BRANCO.ordinal()][TipoRoque.MAIOR.ordinal()] = fenDireitosRoque.indexOf('Q') != -1;
    direitos[CorPeca.PRETO.ordinal()][TipoRoque.MENOR.ordinal()] = fenDireitosRoque.indexOf('k') != -1;
    direitos[CorPeca.PRETO.ordinal()][TipoRoque.MAIOR.ordinal()] = fenDireitosRoque.indexOf('q') != -1;
    return direitos;
  }

  private String getFenPecas() {
    String fenPecas = "";
    String[] linhas = new String[8];
    for (int y = 0; y < 8; y++) {
      linhas[y] = "";
      for (int x = 0; x < 8; x++) {
        PecaTipoCor peca = this.matrizPecasTipoCor[x][y];
        if (peca != null) {
          char charPeca = Utils.charParaTipoPeca(peca.tipoPeca());
          if (peca.corPeca() == CorPeca.BRANCO) {
            charPeca = Character.toUpperCase(charPeca);
          } else {
            charPeca = Character.toLowerCase(charPeca);
          }
          linhas[y] += charPeca;
        } else {
          if (linhas[y].isEmpty()) {
            linhas[y] = "1";
          } else {
            int ultimoIndice = linhas[y].length() - 1;
            char ultimoChar = linhas[y].charAt(ultimoIndice);
            if (Character.isDigit(ultimoChar)) {
              int novoNumero = Character.getNumericValue(ultimoChar) + 1;
              String stringSemUltimo = linhas[y].substring(0, ultimoIndice);
              linhas[y] = stringSemUltimo + novoNumero;
            } else {
              linhas[y] += "1";
            }
          }
        }
      }
    }
    for (int i = 0; i < 8; i++) {
      fenPecas += linhas[i];
      if (i < 7) {
        fenPecas += "/";
      }
    }
    return fenPecas;
  }

  private String getFenJogadorDaVez() {
    return jogadorDaVez == CorPeca.BRANCO ? "w" : "b";
  }

  private String getFenDireitosRoques() {
    String fenDireitosRoques = "";
    fenDireitosRoques += direitosRoque[CorPeca.BRANCO.ordinal()][TipoRoque.MENOR.ordinal()] ? "K" : "";
    fenDireitosRoques += direitosRoque[CorPeca.BRANCO.ordinal()][TipoRoque.MAIOR.ordinal()] ? "Q" : "";
    fenDireitosRoques += direitosRoque[CorPeca.PRETO.ordinal()][TipoRoque.MENOR.ordinal()] ? "k" : "";
    fenDireitosRoques += direitosRoque[CorPeca.PRETO.ordinal()][TipoRoque.MAIOR.ordinal()] ? "q" : "";
    if (fenDireitosRoques.isEmpty()) {
      fenDireitosRoques = "-";
    }
    return fenDireitosRoques;
  }

  private String getFenPassant() {
    return passant != null ? passant.getNotacao() : "-";
  }

  public PecaTipoCor[][] getMatrizPecas() {
    return matrizPecasTipoCor;
  }

  public CorPeca getJogadorDaVez() {
    return jogadorDaVez;
  }

  public boolean[][] getDireitosRoque() {
    return direitosRoque;
  }

  public Coordenada getPassant() {
    return passant;
  }

  public int getContadorMeioLances() {
    return contadorMeioLances;
  }

  public int getContadorLances() {
    return contadorLances;
  }

  public String getChaveParaRepeticao() {
    String[] partesFen = this.codigoFen.split(" ");
    String chaveParaRepeticao = "%s %s %s".formatted(
            partesFen[0],
            partesFen[1],
            partesFen[2]
    );

    if (passantPodeSerRealizado) {
      chaveParaRepeticao += " " + partesFen[3];
    }

    return chaveParaRepeticao;
  }

  public String getCodigoFen() {
    return codigoFen;
  }

}
