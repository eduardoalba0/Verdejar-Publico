package br.edu.ifpr.bsi.verdejar.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.helpers.ViewModelsHelper;
import br.edu.ifpr.bsi.verdejar.dialogs.DialogArvores;
import br.edu.ifpr.bsi.verdejar.dialogs.DialogViewer;
import br.edu.ifpr.bsi.verdejar.model.Arvore;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class ArvoreAdapter extends RecyclerView.Adapter<ArvoreAdapter.ViewHolder> {

    private Activity context;
    private List<Arvore> arvores;
    private DialogArvores dialog;
    private FragmentManager fm;

    public ArvoreAdapter(Activity context, List<Arvore> arvores, FragmentManager fm) {
        this.context = context;
        this.arvores = arvores;
        this.fm = fm;
    }

    public ArvoreAdapter(Activity context, List<Arvore> arvores, DialogArvores dialog) {
        this.context = context;
        this.arvores = arvores;
        this.dialog = dialog;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.adapter_arvores, parent, false);
        return new ArvoreAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.setData(arvores.get(position));
    }

    @Override
    public int getItemCount() {
        if (arvores == null) return 0;
        return arvores.size();
    }

    protected class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Arvore arvore;
        private ViewModelsHelper viewModel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
            viewModel = new ViewModelProvider((ViewModelStoreOwner) context, new ViewModelProvider.NewInstanceFactory()).get(ViewModelsHelper.class);
        }

        @OnClick({R.id.card_arvore, R.id.bt_arvore})
        @Override
        public void onClick(View v) {
            if (dialog != null) {
                viewModel.postArvore(arvore);
                dialog.dismiss();
            } else if (fm != null) {
                new DialogViewer(arvore.getImagem()).show(fm, "Viewer");
            }
        }

        public void setData(Arvore arvore) {
            this.arvore = arvore;
            edl_arvore.setHint(arvore.getEspecie());
            edl_arvore.setHelperText(arvore.getObservacao());
            edtArvore.setText(arvore.getDescricao());
            if (arvore.getImagem() != null)
                Glide.with(context)
                        .load(arvore.getImagem())
                        .placeholder(R.drawable.ic_arvore)
                        .circleCrop()
                        .into(imgArvore);

        }

        @BindView(R.id.img_arvore)
        ImageView imgArvore;
        @BindView(R.id.card_arvore)
        MaterialCardView cardArvore;
        @BindView(R.id.edl_arvore)
        TextInputLayout edl_arvore;
        @BindView(R.id.edt_arvore)
        TextInputEditText edtArvore;
        @BindView(R.id.bt_arvore)
        Button btArvore;

    }
}
