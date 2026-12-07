package com.xadrez.engine;

import com.xadrez.engine.enums.CorPeca;
import com.xadrez.engine.enums.EstadoPartida;
import com.xadrez.engine.enums.TipoPeca;
import com.xadrez.engine.enums.TipoXeque;
import com.xadrez.engine.lances.InstanteDoJogo;
import com.xadrez.engine.lances.LanceCompletoHistorico;
import com.xadrez.engine.lances.LanceRealizado;
import com.xadrez.engine.lances.MeioLanceHistorico;
import com.xadrez.engine.pecas.Peao;
import com.xadrez.engine.pecas.Peca;
import com.xadrez.engine.records.InfoTabuleiroEHistorico;
import com.xadrez.engine.utilitarios.Utils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.CancellationException;
import java.util.concurrent.CompletableFuture;

public class Jogo {
  private Tabuleiro tabuleiro;
  private CorPeca jogadorDaVez;
  private EstadoPartida estadoPartida;
  private CompletableFuture<TipoPeca> promocaoPendente;
  private CorPeca corPromocao;
  private Coordenada coordenadaPromocao;
  private int contadorMeioLances;
  private int contadorLances;
  private ArrayList<LanceCompletoHistorico> historico;
  private static final String chaveRepeticaoInicial = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq";
  private static final String FEN_INICIAL = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

  public Jogo() {
    this.reiniciar();
  }

  public void reiniciar() {
    this.promocaoPendente = null;
    this.corPromocao = null;
    this.coordenadaPromocao = null;
    this.historico = new ArrayList<>();
    this.carregarInstanteDoJogo(new InstanteDoJogo(FEN_INICIAL));
    this.estadoPartida = EstadoPartida.EM_CURSO;
  }

  public Jogo(ArrayList<LanceCompletoHistorico> historico) {
    this.historico = historico;
    MeioLanceHistorico ultimoMeioLance = getUltimoMeioLance();
    String codigoFen = ultimoMeioLance.getInstanteDoJogo().getCodigoFen();
    InstanteDoJogo instanteDoJogo = new InstanteDoJogo(codigoFen);
    this.carregarInstanteDoJogo(instanteDoJogo);
    estadoPartida = this.checarEstadoPartida();
  }

  public MeioLanceHistorico getUltimoMeioLance() {
    if (historico.isEmpty()) return null;
    LanceCompletoHistorico ultimoLanceCompleto = historico.getLast();
    return ultimoLanceCompleto.getMeioLancePreto() != null ? ultimoLanceCompleto.getMeioLancePreto() : ultimoLanceCompleto.getMeioLanceBranco();
  }

  public MeioLanceHistorico getMeioLance(int index) {
    if (historico.isEmpty()) return null;
    int lanceCompletoIndex = index / 2;
    if (lanceCompletoIndex >= historico.size()) return null;
    LanceCompletoHistorico lanceCompleto = historico.get(lanceCompletoIndex);
    return index % 2 == 0 ? lanceCompleto.getMeioLanceBranco() : lanceCompleto.getMeioLancePreto();
  }

  public int getIndexUltimoMeioLance() {
    if (historico.isEmpty()) return -1;
    int index = (historico.size() - 1) * 2;
    LanceCompletoHistorico ultimoLanceCompleto = historico.getLast();
    if (ultimoLanceCompleto.getMeioLancePreto() != null) {
      index++;
    }
    return index;
  }

  public int getTotalMeiosLances() {
    return getIndexUltimoMeioLance() + 1;
  }

  private void carregarInstanteDoJogo(InstanteDoJogo instanteDoJogo) {
    this.tabuleiro = new Tabuleiro(instanteDoJogo.getMatrizPecas(), instanteDoJogo.getDireitosRoque(), instanteDoJogo.getPassant());
    this.jogadorDaVez = instanteDoJogo.getJogadorDaVez();
    this.contadorMeioLances = instanteDoJogo.getContadorMeioLances();
    this.contadorLances = instanteDoJogo.getContadorLances();
  }

  public EstadoPartida getEstadoPartida() {
    return estadoPartida;
  }

  public Coordenada getCoordenadaPromocao() {
    return coordenadaPromocao;
  }

  public CorPeca getCorPromocao() {
    return corPromocao;
  }

  public Tabuleiro getTabuleiro() {
    return tabuleiro;
  }

  public CorPeca getJogadorDaVez() {
    return jogadorDaVez;
  }

  public void desistir(CorPeca corJogador) {
    if (estadoPartida != EstadoPartida.EM_CURSO) return;
    estadoPartida = corJogador == CorPeca.BRANCO ? EstadoPartida.DESISTENCIA_BRANCO : EstadoPartida.DESISTENCIA_PRETO;
  }

  public int getPontuacao(CorPeca corJogador) {
    int pontuacao = 0;
    ArrayList<Peca> pecas = tabuleiro.pecasPorCor(corJogador);
    for (Peca p : pecas) {
      pontuacao += p.getPontuacao();
    }
    return pontuacao;
  }

  public void mudarJogadorDaVez() {
    this.jogadorDaVez = this.jogadorDaVez == CorPeca.BRANCO ? CorPeca.PRETO : CorPeca.BRANCO;
  }

  public void realizarJogada(Peca p, Coordenada cDestino) {
    if (estadoPartida != EstadoPartida.EM_CURSO) {
      throw new IllegalStateException("A partida não está em andamento");
    }

    if (this.jogadorDaVez != p.getCor()) {
      throw new IllegalStateException("Tentou mover peça sem estar na vez");
    }

    ArrayList<Coordenada> lancesValidos = p.lancesValidos();
    boolean lanceValido = lancesValidos.stream().anyMatch(c -> Utils.coordenadasIguais(c, cDestino));

    if (!lanceValido) {
      throw new IllegalStateException("Tentou realizar uma jogada inválida");
    }

    if (precisaPromoverPeao(p, cDestino)) {
      this.promocao(p, cDestino);
    } else {
      this.finalizarJogada(p, cDestino, null);
    }
  }

  private void finalizarJogada(Peca p, Coordenada cDestino, TipoPeca promocao) {
    InfoTabuleiroEHistorico infoHistorico = this.tabuleiro.moverPeca(p, cDestino);

    if (promocao != null) {
      this.atualizarPeaoPromovido(p, cDestino, promocao);
    }

    this.atualizarContadores(p, infoHistorico.pecaCapturada());
    this.mudarJogadorDaVez();

    TipoXeque tipoXeque = this.getTipoXeque(Utils.corInversa(p.getCor()));
    LanceRealizado lanceRealizado = new LanceRealizado(infoHistorico, tipoXeque, promocao);

    InstanteDoJogo instante = this.getInstanteDoJogo();

    this.cadastrarHistorico(lanceRealizado, instante, p);

    this.estadoPartida = this.checarEstadoPartida();
  }

  private void atualizarPeaoPromovido(Peca p, Coordenada cDestino, TipoPeca promocao) {
    Peca novaPeca = Utils.criarPeca(promocao, p.getCor(), cDestino, tabuleiro);
    this.tabuleiro.getMatriz()[cDestino.getX()][cDestino.getY()] = novaPeca;
  }

  private void atualizarContadores(Peca p, TipoPeca pCapturada) {
    if (pCapturada != null || p.getTipoPeca() == TipoPeca.PEAO) {
      this.contadorMeioLances = 0;
    } else {
      this.contadorMeioLances++;
    }

    if (p.getCor() == CorPeca.PRETO) {
      this.contadorLances++;
    }
  }

  private InstanteDoJogo getInstanteDoJogo() {
    return new InstanteDoJogo(this.tabuleiro.getMatriz(), jogadorDaVez, this.tabuleiro.getPassant(), contadorMeioLances, contadorLances);
  }

  private void cadastrarHistorico(LanceRealizado lanceRealizado, InstanteDoJogo instanteDoJogo, Peca p) {
    MeioLanceHistorico meioLance = new MeioLanceHistorico(lanceRealizado, instanteDoJogo);

    if (p.getCor() == CorPeca.BRANCO) {
      historico.add(new LanceCompletoHistorico(meioLance));
    } else {
      LanceCompletoHistorico ultimoLanceCompleto = historico.getLast();
      ultimoLanceCompleto.cadastrarMeioLancePreto(meioLance);
    }
  }

  private TipoXeque getTipoXeque(CorPeca cor) {
    if (tabuleiro.estaEmXeque(cor)) {
      ArrayList<Coordenada> lancesValidos = tabuleiro.todosLancesValidos(cor);
      return lancesValidos.isEmpty() ? TipoXeque.XEQUE_MATE : TipoXeque.XEQUE;
    }
    return null;
  }

  public void promocao(Peca p, Coordenada cDestino) {
    this.estadoPartida = EstadoPartida.AGUARDANDO_PROMOCAO;
    this.promocaoPendente = new CompletableFuture<>();
    this.coordenadaPromocao = cDestino;
    this.corPromocao = p.getCor();

    this.promocaoPendente
            .thenAccept(tipoPeca -> {
              if (tipoPeca == TipoPeca.REI || tipoPeca == TipoPeca.PEAO) {
                throw new IllegalArgumentException("Tipo para promoção errado");
              }

              if (tipoPeca == null) {
                throw new CancellationException("Promoção cancelada");
              }

              this.finalizarJogada(p, cDestino, tipoPeca);
            })
            .exceptionally(erro -> {
              System.out.println(erro.getMessage());
              estadoPartida = EstadoPartida.EM_CURSO;
              return null;
            });
  }

  public void realizarPromocao(TipoPeca tipoPeca) {
    if (this.promocaoPendente == null) {
      throw new IllegalStateException("Nenhuma promoção pendente");
    }

    this.promocaoPendente.complete(tipoPeca);
    this.coordenadaPromocao = null;
    this.corPromocao = null;
    this.promocaoPendente = null;
  }

  private boolean precisaPromoverPeao(Peca p, Coordenada cDestino) {
    if (p instanceof Peao peao) {
      int yFinal = peao.getCor() == CorPeca.PRETO ? 7 : 0;
      return cDestino.getY() == yFinal;
    }
    return false;
  }

  private EstadoPartida checarEstadoPartida() {
    CorPeca cor = this.jogadorDaVez;
    ArrayList<Peca> pecasJogadorDaVez = tabuleiro.pecasPorCor(cor);
    ArrayList<Coordenada> lancesDaVez = tabuleiro.todosLancesValidos(pecasJogadorDaVez);

    EstadoPartida checarXequeMateAfogamento = this.checarXequeMateAfogamento(lancesDaVez, cor);
    if (checarXequeMateAfogamento != null) {
      return checarXequeMateAfogamento;
    }

    ArrayList<Peca> outrasPecas = tabuleiro.pecasPorCor(Utils.corInversa(cor));
    ArrayList<Peca> todasPecas = new ArrayList<>();
    todasPecas.addAll(pecasJogadorDaVez);
    todasPecas.addAll(outrasPecas);

    EstadoPartida checarFaltaMaterial = this.checarFaltaMaterial(todasPecas);
    if (checarFaltaMaterial != null) {
      return checarFaltaMaterial;
    }

    EstadoPartida checarRepeticaoTripla = this.checarRepeticaoTripla();
    if (checarRepeticaoTripla != null) {
      return checarRepeticaoTripla;
    }

    if (this.contadorMeioLances >= 100) {
      return EstadoPartida.EMPATE_50_LANCES;
    }

    return EstadoPartida.EM_CURSO;
  }

  private EstadoPartida checarXequeMateAfogamento(ArrayList<Coordenada> lancesDaVez, CorPeca cor) {
    if (lancesDaVez.isEmpty()) {
      if (this.tabuleiro.estaEmXeque(cor)) {
        return cor == CorPeca.BRANCO ? EstadoPartida.VITORIA_PRETO : EstadoPartida.VITORIA_BRANCO;
      } else {
        return EstadoPartida.EMPATE_AFOGAMENTO;
      }
    }
    return null;
  }

  private EstadoPartida checarFaltaMaterial(ArrayList<Peca> todasPecas) {
    boolean maisDeTresPecas = todasPecas.size() > 3;
    boolean soReisBisposMesmaDiagonal = true;
    int diagonalQueAtua = -1;

    for (Peca peca : todasPecas) {
      TipoPeca tipo = peca.getTipoPeca();
      if (tipo == TipoPeca.PEAO || tipo == TipoPeca.TORRE || tipo == TipoPeca.DAMA) {
        return null;
      }

      if (tipo != TipoPeca.REI && tipo != TipoPeca.BISPO) {
        soReisBisposMesmaDiagonal = false;
      }

      if (soReisBisposMesmaDiagonal && tipo == TipoPeca.BISPO) {
        int x = peca.getCoordenada().getX();
        int y = peca.getCoordenada().getY();
        int diagonalBispo = (x + y) % 2;
        if (diagonalQueAtua == -1) {
          diagonalQueAtua = diagonalBispo;
        } else if (diagonalQueAtua != diagonalBispo) {
          soReisBisposMesmaDiagonal = false;
        }
      }

      if (maisDeTresPecas && !soReisBisposMesmaDiagonal) {
        return null;
      }

    }

    return EstadoPartida.EMPATE_MATERIAL;
  }

  private EstadoPartida checarRepeticaoTripla() {
    ArrayList<String> todosFens = new ArrayList<>();
    todosFens.add(chaveRepeticaoInicial);
    for (LanceCompletoHistorico lance : historico) {
      MeioLanceHistorico lanceBranco = lance.getMeioLanceBranco();
      MeioLanceHistorico lancePreto = lance.getMeioLancePreto();
      todosFens.add(lanceBranco.getInstanteDoJogo().getChaveParaRepeticao());
      if (lancePreto != null) {
        todosFens.add(lancePreto.getInstanteDoJogo().getChaveParaRepeticao());
      }
    }

    while (!todosFens.isEmpty()) {
      String fen = todosFens.getFirst();
      int frequencia = Collections.frequency(todosFens, fen);
      if (frequencia >= 3) {
        return EstadoPartida.EMPATE_TRIPLA_REPETICAO;
      } else {
        todosFens.removeIf(f -> f.equals(fen));
      }
    }

    return null;
  }

}
