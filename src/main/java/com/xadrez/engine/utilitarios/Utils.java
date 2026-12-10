package com.xadrez.engine.utilitarios;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.Tabuleiro;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.pecas.*;
import com.xadrez.engine.records.PecaTipoCor;

public class Utils {
  public static boolean dentroTabuleiro(int x, int y) {
    return x >= 0 && y >= 0 && x <= 7 && y <= 7;
  }

  public static CorPeca corInversa(CorPeca cor) {
    return cor == CorPeca.BRANCO ? CorPeca.PRETO : CorPeca.BRANCO;
  }

  public static boolean dentroTabuleiro(Coordenada c) {
    return dentroTabuleiro(c.getX(), c.getY());
  }

  public static boolean fenValido(String fen) {
    if (fen == null || fen.trim().isEmpty()) {
      return false;
    }

    String[] partes = fen.trim().split("\\s+");
    return partes.length == 6
        && posicaoPecasFenValida(partes[0])
        && corJogadorFenValida(partes[1])
        && direitosRoqueFenValidos(partes[2])
        && passantFenValido(partes[3])
        && contadorMeiaJogadaFenValido(partes[4])
        && contadorJogadaFenValido(partes[5]);
  }

  public static boolean posicaoPecasFenValida(String posicao) {
    if (posicao == null) {
      return false;
    }

    String[] linhas = posicao.split("/", -1);
    if (linhas.length != 8) {
      return false;
    }

    for (String linha : linhas) {
      int casas = 0;
      for (char caractere : linha.toCharArray()) {
        if (caractere >= '1' && caractere <= '8') {
          casas += caractere - '0';
        } else if ("rnbqkpRNBQKP".indexOf(caractere) >= 0) {
          casas++;
        } else {
          return false;
        }
      }

      if (casas != 8) {
        return false;
      }
    }

    return true;
  }

  private static boolean corJogadorFenValida(String cor) {
    return cor.equals("w") || cor.equals("b");
  }

  public static boolean direitosRoqueFenValidos(String direitosRoque) {
    if (direitosRoque == null) {
      return false;
    }

    return direitosRoque.equals("-")
        || (!direitosRoque.isEmpty() && direitosRoque.matches("K?Q?k?q?"));
  }

  public static boolean passantFenValido(String passant) {
    if (passant == null) {
      return false;
    }

    return passant.equals("-") || passant.matches("[a-h][36]");
  }

  private static boolean contadorMeiaJogadaFenValido(String contador) {
    return contador.matches("\\d+");
  }

  private static boolean contadorJogadaFenValido(String contador) {
    return contador.matches("[1-9]\\d*");
  }

  public static boolean coordenadasIguais(Coordenada c1, Coordenada c2) {
    return c1.getX() == c2.getX() && c1.getY() == c2.getY();
  }

  public static char charParaTipoPeca(TipoPeca tipoPeca) {
    return switch (tipoPeca) {
      case PEAO -> 'P';
      case CAVALO -> 'N';
      case BISPO -> 'B';
      case TORRE -> 'R';
      case DAMA -> 'Q';
      case REI -> 'K';
    };
  }

  public static TipoPeca tipoPecaParaChar(char caractere) {
    char c = Character.toLowerCase(caractere);
    return switch (c) {
      case 'p' -> TipoPeca.PEAO;
      case 'n' -> TipoPeca.CAVALO;
      case 'b' -> TipoPeca.BISPO;
      case 'r' -> TipoPeca.TORRE;
      case 'q' -> TipoPeca.DAMA;
      case 'k' -> TipoPeca.REI;
      default -> throw new IllegalStateException("Char de peça inválido");
    };
  }

  public static Peca criarPeca(TipoPeca tipo, CorPeca cor, Coordenada c, Tabuleiro tabuleiro) {
    return switch (tipo) {
      case PEAO -> new Peao(cor, c, tabuleiro);
      case CAVALO -> new Cavalo(cor, c, tabuleiro);
      case BISPO -> new Bispo(cor, c, tabuleiro);
      case TORRE -> new Torre(cor, c, tabuleiro);
      case DAMA -> new Dama(cor, c, tabuleiro);
      case REI -> new Rei(cor, c, tabuleiro);
    };
  }

  public static int pontuacaoPorPeca(TipoPeca tipoPeca) {
    return switch (tipoPeca) {
      case PEAO -> 1;
      case CAVALO, BISPO -> 3;
      case TORRE -> 5;
      case DAMA -> 9;
      case REI -> 0;
    };
  }

}
