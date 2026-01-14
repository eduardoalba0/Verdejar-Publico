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
import br.edu.ifpr.bsi.verdejar.dialogs.DialogSolos;
import br.edu.ifpr.bsi.verdejar.dialogs.DialogViewer;
import br.edu.ifpr.bsi.verdejar.model.Solo;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class SoloAdapter extends RecyclerView.Adapter<SoloAdapter.ViewHolder> {

    private Activity context;
    private List<Solo> solos;
    private DialogSolos dialog;
    private FragmentManager fm;

    public SoloAdapter(Activity context, List<Solo> solos, FragmentManager fm) {
        this.context = context;
        this.solos = solos;
        this.fm = fm;
    }

    public SoloAdapter(Activity context, List<Solo> solos, DialogSolos dialog) {
        this.context = context;
        this.solos = solos;
        this.dialog = dialog;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.adapter_solos, parent, false);
        return new SoloAdapter.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.setData(solos.get(position));
    }

    @Override
    public int getItemCount() {
        if (solos == null) return 0;
        return solos.size();
    }

    protected class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private Solo solo;
        private ViewModelsHelper viewModel;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ButterKnife.bind(this, itemView);
            viewModel = new ViewModelProvider((ViewModelStoreOwner) context, new ViewModelProvider.NewInstanceFactory()).get(ViewModelsHelper.class);
        }

        @OnClick({R.id.card_solo, R.id.bt_solo})
        @Override
        public void onClick(View v) {
            if (dialog != null) {
                viewModel.postSolo(solo);
                dialog.dismiss();
            } else if (fm != null) {
                new DialogViewer(solo.getImagem()).show(fm, "Viewer");
            }
        }

        public void setData(Solo solo) {
            this.solo = solo;
            edl_solo.setHint("Solo");
            edl_solo.setHelperText(solo.getObservacao());
            edtSolo.setText(solo.getDescricao());
            if (solo.getImagem() != null)
                Glide.with(context)
                        .load(solo.getImagem())
                        .placeholder(R.drawable.ic_solo)
                        .circleCrop()
                        .into(imgSolo);

        }

        @BindView(R.id.img_solo)
        ImageView imgSolo;
        @BindView(R.id.card_solo)
        MaterialCardView cardSolo;
        @BindView(R.id.edl_solo)
        TextInputLayout edl_solo;
        @BindView(R.id.edt_solo)
        TextInputEditText edtSolo;
        @BindView(R.id.bt_solo)
        Button btSolo;

    }
}
