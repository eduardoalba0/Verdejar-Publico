package br.edu.ifpr.bsi.verdejar.controller;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;

import com.bumptech.glide.Glide;
import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.adapters.GaleriaAdapter;
import br.edu.ifpr.bsi.verdejar.dialogs.DialogViewer;
import br.edu.ifpr.bsi.verdejar.helpers.FirebaseHelper;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_NORMAL;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_PENDENTE;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_PENDENTE_SEM_AVALIACAO;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_SEM_AVALIACAO;

import java.util.Locale;

public class FragmentSolicitacaoDados extends Fragment implements View.OnClickListener {

    private Solicitacao solicitacao;
    private FirebaseHelper helper;
    private int estilo;

    public FragmentSolicitacaoDados(Solicitacao solicitacao, int estilo) {
        this.solicitacao = solicitacao;
        this.estilo = estilo;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_solicitacao_dados, container, false);
        helper = new FirebaseHelper(getActivity());
        ButterKnife.bind(this, view);
        carregarDados();
        return view;
    }

    @OnClick({R.id.bt_localizacao, R.id.card_arvore, R.id.card_solo, R.id.card_servico, R.id.bt_arvore, R.id.bt_solo})
    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.bt_localizacao:
                Uri gmmIntentUri = Uri.parse("https://www.google.com/maps/search/"
                        + solicitacao.getLocalizacao().getLatitude()
                        + "," + solicitacao.getLocalizacao().getLongitude());
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
                break;
            case R.id.edl_arvore:
            case R.id.bt_arvore:
                new DialogViewer(solicitacao.getArvore().getImagem()).show(getChildFragmentManager(), "Viewer");
                break;
            case R.id.edl_solo:
            case R.id.bt_solo:
                new DialogViewer(solicitacao.getSolo().getImagem()).show(getChildFragmentManager(), "Viewer");
                break;
        }
    }

    private void carregarDados() {
        switch (estilo) {
            case STYLE_NORMAL:
            case STYLE_SEM_AVALIACAO:
                if (solicitacao.getUrlImagens() == null || solicitacao.getUrlImagens().isEmpty())
                    l_imagens.setVisibility(View.GONE);
                else
                    rv_imagens.setAdapter(new GaleriaAdapter(getActivity(), solicitacao.getUrlImagens(), getChildFragmentManager()));
                break;
            case STYLE_PENDENTE:
            case STYLE_PENDENTE_SEM_AVALIACAO:
                if (solicitacao.getLocalCaminhoImagens() == null || solicitacao.getLocalCaminhoImagens().isEmpty())
                    l_imagens.setVisibility(View.GONE);
                else
                    rv_imagens.setAdapter(new GaleriaAdapter(getActivity(), solicitacao.getLocalCaminhoImagens(), getChildFragmentManager()));
                break;
        }
        FlexboxLayoutManager imagensLayoutManager = new FlexboxLayoutManager(getActivity());
        imagensLayoutManager.setFlexDirection(FlexDirection.ROW);
        imagensLayoutManager.setJustifyContent(JustifyContent.CENTER);
        rv_imagens.setLayoutManager(imagensLayoutManager);

        edt_descricao.setText(solicitacao.getDescricao());
        edl_descricao.setHint("Aberta por: " + helper.getUser().getDisplayName().toUpperCase());
        edl_descricao.setHelperText("Em: " + solicitacao.getDataAberturaString());
        edlArvore.setHelperText(solicitacao.getArvore().getEspecie());
        edtArvore.setText(solicitacao.getArvore().getDescricao());
        edlSolo.setHelperText(solicitacao.getSolo().getObservacao());
        edtSolo.setText(solicitacao.getSolo().getDescricao());
        edtServico.setText(solicitacao.getServico().getDescricao());


        if (helper.getUser() != null && helper.getUser().getPhotoUrl() != null) {
            Glide.with(this)
                    .load(helper.getUser().getPhotoUrl())
                    .placeholder(R.drawable.ic_usuario)
                    .circleCrop()
                    .into(imgUsuario);
        }
        if (solicitacao.getArvore().getImagem() != null)
            Glide.with(this)
                    .load(solicitacao.getArvore().getImagem())
                    .placeholder(R.drawable.ic_arvore)
                    .circleCrop()
                    .into(imgArvore);
        else {
            Glide.with(this)
                    .load(R.drawable.ic_arvore)
                    .circleCrop()
                    .into(imgArvore);
        }
        if (solicitacao.getSolo().getImagem() != null)
            Glide.with(this)
                    .load(solicitacao.getSolo().getImagem())
                    .placeholder(R.drawable.ic_solo)
                    .circleCrop()
                    .into(imgSolo);
        else {
            Glide.with(this)
                    .load(R.drawable.ic_solo)
                    .circleCrop()
                    .into(imgSolo);
        }
        if (solicitacao.isConcluida()) {
            cardResposta.setVisibility(View.VISIBLE);
            edtResposta.setText(solicitacao.getResposta());
            edlResposta.setHint("Respondida por: " + solicitacao.getLocalFuncionarioConclusao().getNome().toUpperCase(Locale.ROOT));
            edlResposta.setHelperText("Em: " + solicitacao.getDataConclusaoString());
            if (solicitacao.getLocalFuncionarioConclusao() != null && solicitacao.getLocalFuncionarioConclusao().getUriFoto() != null && !solicitacao.getLocalFuncionarioConclusao().getUriFoto().trim().equals(""))
                Glide.with(this)
                        .load(solicitacao.getLocalFuncionarioConclusao().getUriFoto())
                        .placeholder(R.drawable.ic_usuario)
                        .circleCrop()
                        .into(imgResposta);
            else {
                Glide.with(this)
                        .load(R.drawable.ic_usuario)
                        .circleCrop()
                        .into(imgResposta);
            }
        } else cardResposta.setVisibility(View.GONE);


    }

    @BindView(R.id.edl_arvore)
    TextInputLayout edlArvore;
    @BindView(R.id.edl_solo)
    TextInputLayout edlSolo;
    @BindView(R.id.edl_servico)
    TextInputLayout edlServico;
    @BindView(R.id.edl_descricao)
    TextInputLayout edl_descricao;
    @BindView(R.id.edl_resposta)
    TextInputLayout edlResposta;
    @BindView(R.id.edt_arvore)
    TextInputEditText edtArvore;
    @BindView(R.id.edt_solo)
    TextInputEditText edtSolo;
    @BindView(R.id.edt_servico)
    TextInputEditText edtServico;
    @BindView(R.id.edt_descricao)
    TextInputEditText edt_descricao;
    @BindView(R.id.edt_resposta)
    TextInputEditText edtResposta;
    @BindView(R.id.bt_arvore)
    Button btArvore;
    @BindView(R.id.bt_solo)
    Button btSolo;
    @BindView(R.id.bt_localizacao)
    MaterialButton bt_localizacao;
    @BindView(R.id.img_arvore)
    ImageView imgArvore;
    @BindView(R.id.img_solo)
    ImageView imgSolo;
    @BindView(R.id.img_usuario)
    ImageView imgUsuario;
    @BindView(R.id.img_resposta)
    ImageView imgResposta;
    @BindView(R.id.l_imagens)
    LinearLayout l_imagens;
    @BindView(R.id.rv_imagens)
    RecyclerView rv_imagens;
    @BindView(R.id.card_resposta)
    MaterialCardView cardResposta;
}
