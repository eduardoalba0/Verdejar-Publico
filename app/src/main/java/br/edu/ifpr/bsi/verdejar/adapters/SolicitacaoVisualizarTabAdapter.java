package br.edu.ifpr.bsi.verdejar.adapters;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import br.edu.ifpr.bsi.verdejar.controller.FragmentSolicitacaoAvaliacao;
import br.edu.ifpr.bsi.verdejar.controller.FragmentSolicitacaoDados;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;

import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_NORMAL;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_PENDENTE;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_PENDENTE_SEM_AVALIACAO;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_SEM_AVALIACAO;

public class SolicitacaoVisualizarTabAdapter extends FragmentPagerAdapter {

    private Solicitacao solicitacao;
    private int estilo;

    public SolicitacaoVisualizarTabAdapter(@NonNull FragmentManager fm, Solicitacao solicitacao, int estilo) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.solicitacao = solicitacao;
        this.estilo = estilo;
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return new FragmentSolicitacaoDados(solicitacao, estilo);
            case 1:
                return new FragmentSolicitacaoAvaliacao(solicitacao);
        }
        return null;
    }

    @Override
    public int getCount() {
        switch (estilo) {
            case STYLE_PENDENTE:
            case STYLE_PENDENTE_SEM_AVALIACAO:
            case STYLE_SEM_AVALIACAO:
                return 1;
            default:
                return 2;
        }
    }

}