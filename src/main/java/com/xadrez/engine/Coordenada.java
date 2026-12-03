package com.xadrez.engine;

public class Coordenada {
  private int x;
  private int y;

  public Coordenada(int x, int y) {
    this.x = x;
    this.y = y;
  }

  public Coordenada(String notacao) {
    char coluna = notacao.charAt(0);
    char linha = notacao.charAt(1);

    String abc = "abcdefgh";
    this.x = abc.indexOf(coluna);

    this.y = 8 - Character.getNumericValue(linha);

  }

  public int getX() {
    return x;
  }
  public void setX(int x) {
    this.x = x;
  }

  public int getY() {
    return y;
  }
  public void setY(int y) {
    this.y = y;
  }

  public char getColunaNotacao() {
    String abc = "abcdefgh";
    return abc.charAt(x);
  }

  public int getLinhaNotacao() {
    return 8 - y;
  }

  public String getNotacao() {
    String notacao = "";
    notacao += getColunaNotacao();
    notacao += getLinhaNotacao();
    return notacao;
  }

}
