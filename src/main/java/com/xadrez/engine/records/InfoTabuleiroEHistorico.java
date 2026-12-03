package com.xadrez.engine.records;

import com.xadrez.engine.Coordenada;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.enums.TipoRoque;

public record InfoTabuleiroEHistorico(TipoPeca peca, Coordenada coordOrigem, TipoPeca pecaCapturada, Coordenada coordDestino, boolean informarColuna, boolean informarLinha, boolean passant, TipoRoque tipoRoque) {
}
