package br.edu.ifpr.bsi.verdejar.controller;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.stepstone.stepper.Step;
import com.stepstone.stepper.VerificationError;

import java.util.ArrayList;
import java.util.List;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.dao.ArvoreDAO;
import br.edu.ifpr.bsi.verdejar.dao.ServicoDAO;
import br.edu.ifpr.bsi.verdejar.dao.SoloDAO;
import br.edu.ifpr.bsi.verdejar.helpers.ViewModelsHelper;
import br.edu.ifpr.bsi.verdejar.dialogs.DialogArvores;
import br.edu.ifpr.bsi.verdejar.dialogs.DialogServicos;
import br.edu.ifpr.bsi.verdejar.dialogs.DialogSolos;
import br.edu.ifpr.bsi.verdejar.model.Arvore;
import br.edu.ifpr.bsi.verdejar.model.Servico;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import br.edu.ifpr.bsi.verdejar.model.Solo;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class FragmentSolicitacaoInformacoes extends Fragment implements Step, View.OnClickListener {

    private Solicitacao solicitacao;
    private ViewModelsHelper viewModel;
    private List<Arvore> arvores = new ArrayList<>();
    private List<Solo> solos = new ArrayList<>();
    private List<Servico> servicos = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_solicitacao_informacoes, container, false);
        ButterKnife.bind(this, view);
        solicitacao = new Solicitacao();
        initRecyclerView();
        return view;
    }

    @OnClick({R.id.card_arvore, R.id.card_solo, R.id.card_servico, R.id.bt_arvore, R.id.bt_solo, R.id.bt_servico})
    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.edl_arvore:
            case R.id.bt_arvore:
                new DialogArvores(arvores).show(getChildFragmentManager(), "ArvoreSelector");
                break;
            case R.id.edl_solo:
            case R.id.bt_solo:
                new DialogSolos(solos).show(getChildFragmentManager(), "SoloSelector");
                break;
            case R.id.edl_servico:
            case R.id.bt_servico:
                new DialogServicos(servicos).show(getChildFragmentManager(), "ServicoSelector");
                break;
        }
    }

    public void initRecyclerView() {
        viewModel = new ViewModelProvider(getActivity(), new ViewModelProvider.NewInstanceFactory()).get(ViewModelsHelper.class);
        this.solicitacao = viewModel.getObjetoSolicitacao();

        viewModel.getArvore().observe(getViewLifecycleOwner(), o -> {
            if (o == null) {
                edlArvore.setHelperText("");
                edtArvore.setText("");
                Glide.with(this)
                        .load(R.drawable.ic_arvore)
                        .circleCrop()
                        .into(imgArvore);
            } else {
                edlArvore.setHelperText(o.getEspecie());
                edtArvore.setText(o.getDescricao());
                if (o.getImagem() != null)
                    Glide.with(this)
                            .load(o.getImagem())
                            .placeholder(R.drawable.ic_arvore)
                            .circleCrop()
                            .into(imgArvore);
                else {
                    Glide.with(this)
                            .load(R.drawable.ic_arvore)
                            .circleCrop()
                            .into(imgArvore);
                }
            }
        });
        viewModel.getSolo().observe(getViewLifecycleOwner(), o -> {
            if (o == null) {
                edlSolo.setHelperText("");
                edtSolo.setText("");
                Glide.with(this)
                        .load(R.drawable.ic_solo)
                        .circleCrop()
                        .into(imgSolo);

            } else {
                edlSolo.setHelperText(o.getObservacao());
                edtSolo.setText(o.getDescricao());
                if (o.getImagem() != null)
                    Glide.with(this)
                            .load(o.getImagem())
                            .placeholder(R.drawable.ic_solo)
                            .circleCrop()
                            .into(imgSolo);
                else {
                    Glide.with(this)
                            .load(R.drawable.ic_solo)
                            .circleCrop()
                            .into(imgSolo);
                }
            }
        });
        viewModel.getServico().observe(getViewLifecycleOwner(), o -> {
            if (o == null) {
                edtServico.setText("");
            } else {
                edtServico.setText(o.getDescricao());
            }
        });
        new ArvoreDAO(getActivity()).getAll().addOnSuccessListener(getActivity(), o -> arvores = o.toObjects(Arvore.class));
        new SoloDAO(getActivity()).getAll().addOnSuccessListener(getActivity(), o -> solos = o.toObjects(Solo.class));
        new ServicoDAO(getActivity()).getAll().addOnSuccessListener(getActivity(), o -> servicos = o.toObjects(Servico.class));

    }

    @Nullable
    @Override
    public VerificationError verifyStep() {
        Arvore arvore = viewModel.getObjetoArvore();
        Solo solo = viewModel.getObjetoSolo();
        Servico servico = viewModel.getObjetoServico();
        if (arvore == null || arvore.get_ID() == null) {
            btArvore.setError(getString(R.string.str_erro_selecionar_especie));
            return new VerificationError(getString(R.string.str_erro_selecionar_especie));
        }
        if (solo == null || solo.get_ID() == null) {
            btSolo.setError(getString(R.string.str_erro_selecionar_solo));
            return new VerificationError(getString(R.string.str_erro_selecionar_solo));
        }
        if (servico == null || servico.get_ID() == null) {
            btServico.setError(getString(R.string.str_erro_selecionar_servico));
            return new VerificationError(getString(R.string.str_erro_selecionar_servico));
        }
        solicitacao.setArvore(arvore);
        solicitacao.setSolo(solo);
        solicitacao.setServico(servico);
        viewModel.postSolicitacao(solicitacao);
        return null;
    }

    @Override
    public void onError(@NonNull VerificationError error) {
        Snackbar.make(getView(), error.getErrorMessage(), BaseTransientBottomBar.LENGTH_LONG)
                .setBackgroundTint(getResources().getColor(R.color.ms_errorColor))
                .setTextColor(getResources().getColor(R.color.ms_white))
                .show();

    }

    @Override
    public void onSelected() {
    }

    @BindView(R.id.edl_arvore)
    TextInputLayout edlArvore;
    @BindView(R.id.edt_arvore)
    TextInputEditText edtArvore;
    @BindView(R.id.bt_arvore)
    Button btArvore;
    @BindView(R.id.img_arvore)
    ImageView imgArvore;
    @BindView(R.id.edl_solo)
    TextInputLayout edlSolo;
    @BindView(R.id.edt_solo)
    TextInputEditText edtSolo;
    @BindView(R.id.bt_solo)
    Button btSolo;
    @BindView(R.id.img_solo)
    ImageView imgSolo;
    @BindView(R.id.edl_servico)
    TextInputLayout edlServico;
    @BindView(R.id.edt_servico)
    TextInputEditText edtServico;
    @BindView(R.id.bt_servico)
    Button btServico;
    @BindView(R.id.edl_comentario)
    TextInputLayout edl_comentario;
    @BindView(R.id.edt_comentario)
    TextInputEditText edt_comentario;


}
