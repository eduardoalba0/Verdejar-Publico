package br.edu.ifpr.bsi.verdejar.adapters;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.controller.ActivitySolicitacaoVisualizar;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_NORMAL;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_PENDENTE;

public class SolicitacoesAdapter extends RecyclerView.Adapter<SolicitacoesAdapter.ViewHolder> {

    private Activity context;
    private List<Solicitacao> solicitacoes;
    private int estilo;

    public SolicitacoesAdapter(Activity context, List<Solicitacao> solicitacoes, int estilo) {
        this.context = context;
        this.solicitacoes = solicitacoes;
        this.estilo = estilo;
    }

    public SolicitacoesAdapter(Activity context, List<Solicitacao> solicitacoes) {
        this.context = context;
        this.solicitacoes = solicitacoes;
        this.estilo = STYLE_NORMAL;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.adapter_solicitacoes, parent, false);
        return new SolicitacoesAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.setData(solicitacoes.get(position));
    }

    @Override
    public int getItemCount() {
        return solicitacoes.size();
    }

    protected class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Solicitacao solicitacao;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
            itemView.setOnClickListener(this);
        }

        @OnClick({R.id.bt_solicitacao, R.id.card_solicitacao, R.id.img_solicitacao})
        @Override
        public void onClick(View view) {
            Intent intent = new Intent(context, ActivitySolicitacaoVisualizar.class);
            intent.putExtra("Solicitacao", solicitacao);
            intent.putExtra("Estilo", estilo);
            context.startActivity(intent);
        }

        public void setData(Solicitacao solicitacao) {
            this.solicitacao = solicitacao;
            edlSolicitacao.setHelperText(solicitacao.getLocalizacao().getEndereco());
            edlSolicitacao.setHint(solicitacao.getServico().getDescricao());
            edtSolicitacao.setText(solicitacao.getArvore().getDescricao());
            switch (estilo) {
                case STYLE_NORMAL:
                    carregarImagens(solicitacao.getUrlImagens());
                    break;
                case STYLE_PENDENTE:
                    carregarImagens(solicitacao.getLocalCaminhoImagens());
                    break;
            }
        }

        private void carregarImagens(List<String> imagens) {
            if (imagens != null && !imagens.isEmpty()) {
                Glide.with(itemView)
                        .load(Uri.parse(imagens.get(0)))
                        .circleCrop()
                        .placeholder(R.mipmap.ic_launcher_foreground)
                        .into(img_solicitacao);
            } else if (solicitacao != null && solicitacao.getArvore() != null && solicitacao.getArvore().getImagem() != null) {
                Glide.with(itemView)
                        .load(Uri.parse(solicitacao.getArvore().getImagem()))
                        .circleCrop()
                        .placeholder(R.mipmap.ic_launcher_foreground)
                        .into(img_solicitacao);
            }
        }

        @BindView(R.id.img_solicitacao)
        ImageView img_solicitacao;
        @BindView(R.id.edl_solicitacao)
        TextInputLayout edlSolicitacao;
        @BindView(R.id.edt_solicitacao)
        TextInputEditText edtSolicitacao;
        @BindView(R.id.card_solicitacao)
        MaterialCardView card_solicitacao;
        @BindView(R.id.bt_solicitacao)
        Button btSolicitacao;
    }
}
