package com.xadrez.engine.enums;

//Quando adicionar cronometro, adicionar acabou tempo branco, acabou tempo preto e acabou tempo, mas adversário sem material
public enum EstadoPartida {
  EM_CURSO,
  AGUARDANDO_PROMOCAO,
  VITORIA_BRANCO,
  VITORIA_PRETO,
  DESISTENCIA_BRANCO,
  DESISTENCIA_PRETO,
  EMPATE_AFOGAMENTO,
  EMPATE_MATERIAL,
  EMPATE_ACORDO,
  EMPATE_TRIPLA_REPETICAO,
  EMPATE_50_LANCES
}
