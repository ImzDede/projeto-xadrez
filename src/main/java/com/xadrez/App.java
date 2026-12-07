package com.xadrez;

import com.xadrez.engine.Jogo;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.interfaces.TabuleiroInterface;
import com.xadrez.interfaces.HistoricoInterface;
import com.xadrez.interfaces.ResultadoPartidaInterface;
import processing.core.PApplet;
import processing.event.MouseEvent;

public class App extends PApplet {

  static Jogo jogo = new Jogo();
  static TabuleiroInterface tabuleiroInterface = new TabuleiroInterface(0,0,600, jogo);
  static HistoricoInterface historicoInterface = new HistoricoInterface(612, 0, 278, 600, jogo, tabuleiroInterface);
  static ResultadoPartidaInterface resultadoPartidaInterface = new ResultadoPartidaInterface(0, 0, 600, jogo, tabuleiroInterface);

  @Override
  public void settings() {
    size(900, 600);
  }

  @Override
  public void setup() {
    this.noStroke();
    tabuleiroInterface.carregarImagens(this);
  }

  @Override
  public void draw() {
    tabuleiroInterface.draw(this);
    historicoInterface.draw(this);
    resultadoPartidaInterface.draw(this);
  }

  @Override
  public void mouseClicked() {
    tabuleiroInterface.mouseClicked(this);
    historicoInterface.mouseClicked(this);
    resultadoPartidaInterface.mouseClicked(this);
  }

  @Override
  public void mouseWheel(MouseEvent event) {
    historicoInterface.mouseWheel(event);
  }

  //RETIRAR, APENAS DEBUG
  @Override
  public void keyPressed() {
    if (key == CODED) {
      if (keyCode == UP) {
        boolean mostrar = tabuleiroInterface.getMostrarPossiveisLances();
        tabuleiroInterface.setMostrarPossiveisLances(!mostrar);
      } else if (keyCode == DOWN) {
        boolean mostrar = tabuleiroInterface.getMostrarUltimoLance();
        tabuleiroInterface.setMostrarUltimoLance(!mostrar);
      } else if (keyCode == LEFT) {
        tabuleiroInterface.voltarLance();
      } else if (keyCode == RIGHT) {
        tabuleiroInterface.passarLance();
      }
    }

    if (key == 'w') {
      jogo.desistir(CorPeca.BRANCO);
      println(jogo.getEstadoPartida());
    } else if (key == 'b') {
      jogo.desistir(CorPeca.PRETO);
      println(jogo.getEstadoPartida());
    }
  }

  public static void main(String[] args) {
    PApplet.main("com.xadrez.App");
  }
}
