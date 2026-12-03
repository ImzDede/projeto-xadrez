package com.xadrez.engine.lances;

public class MeioLanceHistorico {
  private LanceRealizado lanceRealizado;
  private InstanteDoJogo instanteDoJogo;

  public MeioLanceHistorico(LanceRealizado lanceRealizado,  InstanteDoJogo instanteDoJogo) {
    this.lanceRealizado = lanceRealizado;
    this.instanteDoJogo = instanteDoJogo;
  }

  public LanceRealizado getLanceRealizado() {
    return lanceRealizado;
  }

  public InstanteDoJogo getInstanteDoJogo() {
    return instanteDoJogo;
  }

}
