package br.edu.ifpr.bsi.verdejar.model;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.util.Objects;

public class Solo implements Serializable {
    private String _ID;
    private String descricao;
    private String observacao;
    private String imagem;

    public Solo() {

    }

    public Solo(String _ID) {
        this._ID = _ID;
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

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public String getImagem() {
        return imagem;
    }

    public void setImagem(String imagem) {
        this.imagem = imagem;
    }

    @NonNull
    @Override
    public String toString() {
        return this.descricao;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Solo arvore = (Solo) o;
        return _ID.equals(arvore._ID);
    }

    @Override
    public int hashCode() {
        return Objects.hash(_ID);
    }
}
