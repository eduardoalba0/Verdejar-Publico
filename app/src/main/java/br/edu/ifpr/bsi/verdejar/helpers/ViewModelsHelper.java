package br.edu.ifpr.bsi.verdejar.helpers;

import android.net.Uri;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.google.gson.Gson;

import br.edu.ifpr.bsi.verdejar.model.Arvore;
import br.edu.ifpr.bsi.verdejar.model.Servico;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import br.edu.ifpr.bsi.verdejar.model.Solo;

public class ViewModelsHelper extends ViewModel {

    private List<Solicitacao> listSolicitacao;
    private Solicitacao solicitacao;
    private Arvore arvore;
    private Solo solo;
    private Servico servico;
    private List<Uri> imagens;

    private MutableLiveData<List<Solicitacao>> listSolicitacaoLiveData;
    private MutableLiveData<Solicitacao> solicitacaoLiveData;
    private MutableLiveData<Arvore> arvoreLiveData;
    private MutableLiveData<Solo> soloLiveData;
    private MutableLiveData<Servico> servicoLiveData;
    private MutableLiveData<Uri> imagemLiveData;
    private MutableLiveData<List<Uri>> imagensLiveData;

    public ViewModelsHelper() {
        listSolicitacaoLiveData = new MutableLiveData<>();
        solicitacaoLiveData = new MutableLiveData<>();
        arvoreLiveData = new MutableLiveData<>();
        soloLiveData = new MutableLiveData<>();
        servicoLiveData = new MutableLiveData<>();
        imagemLiveData = new MutableLiveData<>();
        imagensLiveData = new MutableLiveData<>();
        listSolicitacao = new ArrayList<>();
        solicitacao = new Solicitacao();
        servico = new Servico();
        arvore = new Arvore();
        solo = new Solo();
        imagens = new ArrayList<>();
        solicitacaoLiveData.postValue(solicitacao);
        imagensLiveData.postValue(imagens);
    }


    public MutableLiveData<Arvore> getArvore() {
        return arvoreLiveData;
    }

    public MutableLiveData<Solo> getSolo() {
        return soloLiveData;
    }

    public MutableLiveData<Servico> getServico() {
        return servicoLiveData;
    }

    public MutableLiveData<Uri> getImagem() {
        return imagemLiveData;
    }

    public MutableLiveData<List<Uri>> getImagens() {
        return imagensLiveData;
    }

    public MutableLiveData<List<Solicitacao>> getSolicitacoes() {
        return listSolicitacaoLiveData;
    }

    public void postListSolicitacao(List<Solicitacao> listSolicitacao) {
        this.listSolicitacao = listSolicitacao;
        listSolicitacaoLiveData.postValue(listSolicitacao);
    }

    public void postSolicitacao(Solicitacao solicitacao) {
        this.solicitacao = solicitacao;
        solicitacaoLiveData.postValue(solicitacao);
    }

    public void postServico(Servico servico) {
        this.servico = servico;
        servicoLiveData.postValue(servico);

    }

    public void postArvore(Arvore arvore) {
        this.arvore = arvore;
        arvoreLiveData.postValue(arvore);
    }

    public void postSolo(Solo solo) {
        this.solo = solo;
        soloLiveData.postValue(solo);
    }

    public void addSolicitacao(Solicitacao value) {
        listSolicitacao.add(value);
        listSolicitacaoLiveData.postValue((listSolicitacao));
    }

    public void addImage(Uri imagem) {
        imagens.add(imagem);
        imagensLiveData.postValue(imagens);
    }

    public void removeImage(int index) {
        imagens.remove(index);
        imagensLiveData.postValue(imagens);
    }

    public void clearListSolicitacao(){
        listSolicitacao.clear();
        listSolicitacaoLiveData.postValue(listSolicitacao);
    }
    public List<Uri> getListImagens() {
        return imagens;
    }

    public List<Solicitacao> getListSolicitacao() {
        return listSolicitacao;
    }

    public Solicitacao getObjetoSolicitacao() {
        return solicitacao;
    }

    public Servico getObjetoServico() {
        return servico;
    }

    public Arvore getObjetoArvore() {
        return arvore;
    }

    public Solo getObjetoSolo() {
        return solo;
    }

    public void removeAll() {
        listSolicitacaoLiveData = new MutableLiveData<>();
        solicitacaoLiveData = new MutableLiveData<>();
        arvoreLiveData = new MutableLiveData<>();
        soloLiveData = new MutableLiveData<>();
        servicoLiveData = new MutableLiveData<>();
        imagemLiveData = new MutableLiveData<>();
        imagensLiveData = new MutableLiveData<>();
        listSolicitacao = new ArrayList<>();
        solicitacao = new Solicitacao();
        servico = new Servico();
        arvore = new Arvore();
        solo = new Solo();
        imagens = new ArrayList<>();
        solicitacaoLiveData.postValue(solicitacao);
        imagensLiveData.postValue(imagens);
    }
}
