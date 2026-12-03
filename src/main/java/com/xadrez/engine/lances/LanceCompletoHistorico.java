package com.xadrez.engine.lances;

public class LanceCompletoHistorico {
  private MeioLanceHistorico meioLanceBranco;
  private MeioLanceHistorico meioLancePreto;

  public LanceCompletoHistorico(MeioLanceHistorico meioLanceBranco) {
    this.meioLanceBranco = meioLanceBranco;
  }

  public MeioLanceHistorico getMeioLanceBranco() {
    return meioLanceBranco;
  }

  public void cadastrarMeioLancePreto(MeioLanceHistorico meioLancePreto) {
    if (this.meioLancePreto == null) {
      this.meioLancePreto = meioLancePreto;
    } else {
      throw new IllegalStateException("Tentou cadastrar lance já cadastrado");
    }
  }

  public MeioLanceHistorico getMeioLancePreto() {
    return meioLancePreto;
  }

}
