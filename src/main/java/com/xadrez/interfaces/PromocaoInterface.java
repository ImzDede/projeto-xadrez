package com.xadrez.interfaces;

import com.xadrez.App;
import com.xadrez.engine.Jogo;
import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.TipoPeca;
import processing.core.PApplet;

public class PromocaoInterface extends ElementoDeInterface {
  private final CorPeca cor;
  private final TipoPeca[] tipos;
  private final int direcao;
  private final Jogo jogo;
  private final TabuleiroInterface tabuleiroInterface;

  public PromocaoInterface(float x, float y, float tQuadrado, CorPeca cor, Jogo jogo, TabuleiroInterface tabuleiroInterface) {
    super(x, y, tQuadrado);
    this.cor = cor;
    this.tipos = new TipoPeca[]{
            TipoPeca.DAMA,
            TipoPeca.TORRE,
            TipoPeca.BISPO,
            TipoPeca.CAVALO,
            null
    };
    this.jogo = jogo;
    this.direcao = cor == CorPeca.BRANCO ? 1 : -1;
    this.tabuleiroInterface = tabuleiroInterface;
  }

  private int alturaHover(PApplet p) {
    float limiteSuperior = direcao == 1 ? this.y : this.y - 3.5f * this.w;
    float limiteInferior = direcao == 1 ? this.y + 4.5f * this.w : this.y + this.w;

    if (p.mouseX >= this.x && p.mouseX < this.x + this.w && p.mouseY >= limiteSuperior && p.mouseY < limiteInferior) {
      if (direcao == 1) {
        return (int) Math.floor((p.mouseY - this.y) / this.w);
      }

      return (int) Math.ceil((this.y - p.mouseY) / this.w);
    }

    return -1;
  }

  public void draw(PApplet p) {
    p.rect(x, y, w, h);
    for (int i = 0; i < 5; i++) {
      if (i < 4) {
        p.fill(Cores.PROMOCAO_FUNDO);
        p.rect(this.x, this.y + i * w * direcao, w, w);
        p.image(App.imagensPecas[cor.ordinal()][tipos[i].ordinal()], this.x + 0.1f * w, this.y + 0.1f * w + i * w * direcao, w * 0.8f, w * 0.8f);
      } else {
        float fator = direcao == 1 ? 0 : (float) -0.5;
        p.fill(Cores.PROMOCAO_FUNDO_X);
        p.rect(this.x, this.y + (i+fator) * w * direcao, w, w / 2);
        p.textAlign(PApplet.CENTER, PApplet.CENTER);
        p.fill(Cores.PROMOCAO_X);
        p.textSize(w/3);
        p.text("x", this.x + w / 2, this.y + (i+fator) * w * direcao + w / 4);
      }
    }

    int alturaHover = this.alturaHover(p);
    if (alturaHover != -1) {
      p.fill(Cores.PROMOCAO_HOVER);
      if (alturaHover < 4) {
        p.rect(this.x, this.y + alturaHover * w * direcao, w, w);
      } else {
        float fator = direcao == 1 ? 0 : (float) -0.5;
        p.rect(this.x, this.y + (alturaHover + fator) * w * direcao, w, w / 2);
      }
    }
  }

    public void mouseClicked (PApplet p, HistoricoInterface historicoInterface){
      int alturaHover = this.alturaHover(p);
      if (alturaHover != -1) {
        jogo.realizarPromocao(tipos[alturaHover]);
        this.tabuleiroInterface.removerPromocaoInterface();
        this.tabuleiroInterface.verificarECriarResultadoPartidaInterface(historicoInterface);
        if (alturaHover != 4) {
          historicoInterface.adicionarNovoBotao();
          tabuleiroInterface.atualizarCapturasEPontos(-1);
        }
      }
    }
  }
