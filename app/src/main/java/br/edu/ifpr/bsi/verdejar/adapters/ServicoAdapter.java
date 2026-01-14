package br.edu.ifpr.bsi.verdejar.adapters;

import android.app.Activity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.google.android.material.chip.Chip;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;
import androidx.recyclerview.widget.RecyclerView;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.helpers.ViewModelsHelper;
import br.edu.ifpr.bsi.verdejar.dialogs.DialogServicos;
import br.edu.ifpr.bsi.verdejar.model.Servico;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class ServicoAdapter extends RecyclerView.Adapter<ServicoAdapter.ViewHolder> {

    private Activity context;
    private List<Servico> servicos;
    private DialogServicos dialog;

    public ServicoAdapter(Activity context, List<Servico> servicos, DialogServicos dialog) {
        this.context = context;
        this.servicos = servicos;
        this.dialog = dialog;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.adapter_servicos, parent, false);
        return new ServicoAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.setData(servicos.get(position));
    }

    @Override
    public int getItemCount() {
        if (servicos == null) return 0;
        return servicos.size();
    }

    protected class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Servico servico;
        private ViewModelsHelper viewModel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
            viewModel = new ViewModelProvider((ViewModelStoreOwner) context, new ViewModelProvider.NewInstanceFactory()).get(ViewModelsHelper.class);
        }

        @OnClick(R.id.chip_servico)
        @Override
        public void onClick(View v) {
            viewModel.postServico(servico);
            dialog.dismiss();
        }

        public void setData(Servico servico) {
            this.servico = servico;
            chip_servico.setText(servico.getDescricao());
        }

        @BindView(R.id.chip_servico)
        Chip chip_servico;
    }
}
