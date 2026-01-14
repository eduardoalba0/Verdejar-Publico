package br.edu.ifpr.bsi.verdejar.controller;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.adapters.SolicitacoesAdapter;
import br.edu.ifpr.bsi.verdejar.dao.ArvoreDAO;
import br.edu.ifpr.bsi.verdejar.dao.ServicoDAO;
import br.edu.ifpr.bsi.verdejar.dao.SolicitacaoDAO;
import br.edu.ifpr.bsi.verdejar.dao.SoloDAO;
import br.edu.ifpr.bsi.verdejar.dao.UsuarioDAO;
import br.edu.ifpr.bsi.verdejar.helpers.ViewModelsHelper;
import br.edu.ifpr.bsi.verdejar.model.Arvore;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import butterknife.BindView;
import butterknife.ButterKnife;

public class FragmentTabSolicitacoes extends Fragment {

    private boolean concluidas;
    private ViewModelsHelper viewModel;
    private List<Solicitacao> solicitacoes;
    private List<Solicitacao> localSolicitacoes;
    private SolicitacoesAdapter adapter;

    public FragmentTabSolicitacoes(boolean concluidas) {
        this.concluidas = concluidas;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tab_solicitacoes, container, false);
        ButterKnife.bind(this, view);
        initRecyclerView();
        return view;
    }


    public void initRecyclerView() {
        viewModel = new ViewModelProvider(getActivity(), new ViewModelProvider.AndroidViewModelFactory(getActivity().getApplication())).get(ViewModelsHelper.class);

        viewModel.getSolicitacoes().observe(getActivity(), o -> {
            if (solicitacoes == null) {
                localSolicitacoes = new ArrayList<>();
                solicitacoes =o;
                for (Solicitacao solicitacao : solicitacoes) {
                    if (solicitacao.isConcluida() == concluidas) {
                        localSolicitacoes.add(solicitacao);
                    }
                }
            }
            if (adapter == null) {
                adapter = new SolicitacoesAdapter(getActivity(), localSolicitacoes);
                rv_solicitacoes.setLayoutManager(new GridLayoutManager(getActivity(), 1, GridLayoutManager.VERTICAL, false));
                rv_solicitacoes.setAdapter(adapter);
            } else {
                localSolicitacoes = new ArrayList<>();
                solicitacoes = o;
                for (Solicitacao solicitacao : solicitacoes) {
                    if (solicitacao.isConcluida() == concluidas) {
                        localSolicitacoes.add(solicitacao);
                    }
                }
                adapter.notifyDataSetChanged();
            }
        });

    }

    @BindView(R.id.rv_solicitacoes)
    RecyclerView rv_solicitacoes;
}
