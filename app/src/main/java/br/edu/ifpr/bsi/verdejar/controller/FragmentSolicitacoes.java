package br.edu.ifpr.bsi.verdejar.controller;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.viewpager.widget.ViewPager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.adapters.SolicitacoesAdapter;
import br.edu.ifpr.bsi.verdejar.adapters.SolicitacoesTabAdapter;
import br.edu.ifpr.bsi.verdejar.dao.ArvoreDAO;
import br.edu.ifpr.bsi.verdejar.dao.ServicoDAO;
import br.edu.ifpr.bsi.verdejar.dao.SolicitacaoDAO;
import br.edu.ifpr.bsi.verdejar.dao.SoloDAO;
import br.edu.ifpr.bsi.verdejar.helpers.FirebaseHelper;
import br.edu.ifpr.bsi.verdejar.helpers.SharedPreferencesHelper;
import br.edu.ifpr.bsi.verdejar.helpers.ViewModelsHelper;
import br.edu.ifpr.bsi.verdejar.model.Arvore;
import br.edu.ifpr.bsi.verdejar.model.Aviso;
import br.edu.ifpr.bsi.verdejar.model.Servico;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import br.edu.ifpr.bsi.verdejar.model.Solo;
import br.edu.ifpr.bsi.verdejar.model.Usuario;
import butterknife.BindView;
import butterknife.ButterKnife;

public class FragmentSolicitacoes extends Fragment {

    private SolicitacoesTabAdapter adapter;

    private FirebaseHelper helper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_solicitacoes, container, false);
        ButterKnife.bind(this, view);
        helper = new FirebaseHelper(getActivity());
        preencherCampos();
        initTabLayout();
        return view;
    }

    private void preencherCampos() {
        Usuario usuario = new Usuario();
        usuario.set_ID(helper.getUser().getUid());
        bt_usuario.setHint(getResources().getString(R.string.str_ola));
        edt_usuario.setText(helper.getUser().getDisplayName());
        if (helper.getUser().getPhotoUrl() != null)
            Glide.with(this)
                    .load(helper.getUser().getPhotoUrl())
                    .placeholder(R.drawable.ic_usuario)
                    .circleCrop()
                    .into(img_usuario);
    }

    public void initTabLayout() {
        adapter = new SolicitacoesTabAdapter(getChildFragmentManager());
        pager_solicitacoes.setAdapter(adapter);
        tab_solicitacoes.setupWithViewPager(pager_solicitacoes);
        tab_solicitacoes.getTabAt(0).setText(R.string.str_solicitacao_em_andamento);
        tab_solicitacoes.getTabAt(1).setText(R.string.str_solicitacao_encerrada);
    }

    @BindView(R.id.img_usuario)
    ImageView img_usuario;
    @BindView(R.id.bt_usuario)
    TextInputLayout bt_usuario;
    @BindView(R.id.edt_usuario)
    TextInputEditText edt_usuario;
    @BindView(R.id.pager_solicitacoes)
    ViewPager pager_solicitacoes;
    @BindView(R.id.tab_solicitacoes)
    TabLayout tab_solicitacoes;
}
