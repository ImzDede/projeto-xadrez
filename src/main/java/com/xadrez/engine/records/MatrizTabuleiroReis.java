package com.xadrez.engine.records;

import com.xadrez.engine.pecas.Peca;
import com.xadrez.engine.pecas.Rei;

public record MatrizTabuleiroReis(Peca[][] matrizPecas, Rei reiBranco, Rei reiPreto) {
}
