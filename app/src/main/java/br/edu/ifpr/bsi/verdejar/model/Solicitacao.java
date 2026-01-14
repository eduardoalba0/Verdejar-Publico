package br.edu.ifpr.bsi.verdejar.model;

import com.google.firebase.firestore.Exclude;
import com.google.firebase.firestore.ServerTimestamp;

import java.io.Serializable;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

import androidx.annotation.NonNull;

public class Solicitacao implements Serializable {

    public static final int STYLE_NORMAL = 0,
            STYLE_PENDENTE = 1,
            STYLE_SEM_AVALIACAO = 2,
            STYLE_PENDENTE_SEM_AVALIACAO = 3;

    private boolean concluida;
    private String _ID;
    private String descricao;
    private String resposta;
    private Localizacao localizacao;
    private Avaliacao avaliacao;
    private Date dataConclusao;
    private String usuario_ID;
    private String funcionarioConclusao_ID;
    private String arvore_ID;
    private String servico_ID;
    private String solo_ID;
    private List<String> urlImagens;

    @ServerTimestamp
    private Date dataAbertura;
    @Exclude
    private Usuario usuario;
    @Exclude
    private Usuario localFuncionarioConclusao;
    @Exclude
    private Arvore arvore;
    @Exclude
    private Servico servico;
    @Exclude
    private Solo solo;
    @Exclude
    private List<String> localCaminhoImagens;
    @Exclude
    private String dataAberturaString;
    @Exclude
    private String dataConclusaoString;

//---------------------- Encapsulamento ----------------------


    public Solicitacao() {
        urlImagens = new ArrayList<>();
    }

    public boolean isConcluida() {
        return concluida;
    }

    public void setConcluida(boolean concluida) {
        this.concluida = concluida;
    }

    public String get_ID() {
        return _ID;
    }

    public void set_ID(String _ID) {
        this._ID = _ID;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getResposta() {
        return resposta;
    }

    public void setResposta(String resposta) {
        this.resposta = resposta;
    }

    public Localizacao getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(Localizacao localizacao) {
        this.localizacao = localizacao;
    }

    public Avaliacao getAvaliacao() {
        return avaliacao;
    }

    public void setAvaliacao(Avaliacao avaliacao) {
        this.avaliacao = avaliacao;
    }

    public String getUsuario_ID() {
        return usuario_ID;
    }

    public void setUsuario_ID(String usuario_ID) {
        this.usuario_ID = usuario_ID;
    }

    public String getFuncionarioConclusao_ID() {
        return funcionarioConclusao_ID;
    }

    public void setFuncionarioConclusao_ID(String funcionarioConclusao_ID) {
        this.funcionarioConclusao_ID = funcionarioConclusao_ID;
    }

    public String getArvore_ID() {
        return arvore_ID;
    }

    public void setArvore_ID(String arvore_ID) {
        this.arvore_ID = arvore_ID;
    }

    public String getServico_ID() {
        return servico_ID;
    }

    public void setServico_ID(String servico_ID) {
        this.servico_ID = servico_ID;
    }

    public String getSolo_ID() {
        return solo_ID;
    }

    public void setSolo_ID(String solo_ID) {
        this.solo_ID = solo_ID;
    }

    public List<String> getUrlImagens() {
        return urlImagens;
    }

    public void setUrlImagens(List<String> urlImagens) {
        this.urlImagens = urlImagens;
    }

    public Date getDataAbertura() {
        return dataAbertura;
    }

    public void setDataAbertura(Date data) {
        if (dataAberturaString == null || dataAberturaString.isEmpty()) {
            DateFormat df = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, new Locale("pt", "BR"));
            dataAberturaString = df.format(data);
        }
        this.dataAbertura = data;
    }

    public Date getDataConclusao() {
        return dataConclusao;
    }

    public void setDataConclusao(Date dataConclusao) {
        if (dataConclusao != null)
            if (dataConclusaoString == null || dataConclusaoString.isEmpty()) {
                DateFormat df = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT,
                        new Locale("pt", "BR"));
                dataConclusaoString = df.format(dataConclusao);
            }
        this.dataConclusao = dataConclusao;
    }

    @Exclude
    public String getDataAberturaString() {
        return dataAberturaString;
    }

    @Exclude
    public String getDataConclusaoString() {
        return dataConclusaoString;
    }

    public void setDataAberturaString(String dataTempoString) {
        this.dataAberturaString = dataTempoString;
    }
    @Exclude
    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Exclude
    public Usuario getLocalFuncionarioConclusao() {
        return localFuncionarioConclusao;
    }

    public void setLocalFuncionarioConclusao(Usuario localFuncionarioConclusao) {
        this.localFuncionarioConclusao = localFuncionarioConclusao;
    }

    @Exclude
    public Arvore getArvore() {
        return arvore;
    }

    public void setArvore(Arvore arvore) {
        if (arvore != null)
            this.arvore_ID = arvore.get_ID();
        this.arvore = arvore;
    }

    @Exclude
    public Servico getServico() {
        return servico;
    }

    public void setServico(Servico servico) {
        if (servico != null)
            this.servico_ID = servico.get_ID();
        this.servico = servico;
    }

    @Exclude
    public Solo getSolo() {
        return solo;
    }

    public void setSolo(Solo solo) {
        if (solo != null)
            this.solo_ID = solo.get_ID();
        this.solo = solo;
    }

    @Exclude
    public List<String> getLocalCaminhoImagens() {
        return localCaminhoImagens;
    }

    public void setLocalCaminhoImagens(List<String> localCaminhoImagens) {
        this.localCaminhoImagens = localCaminhoImagens;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Solicitacao solicitacao = (Solicitacao) o;
        return _ID.equals(solicitacao._ID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(_ID);
    }

    @NonNull
    @Override
    public String toString() {
        return this.descricao;
    }

}
