package br.edu.ifpr.bsi.verdejar.dialogs;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import com.google.android.flexbox.FlexDirection;
import com.google.android.flexbox.FlexboxLayoutManager;
import com.google.android.flexbox.JustifyContent;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.adapters.ServicoAdapter;
import br.edu.ifpr.bsi.verdejar.model.Servico;
import butterknife.BindView;
import butterknife.ButterKnife;

public class DialogServicos extends BottomSheetDialogFragment {

    private List<Servico> servicos;

    public DialogServicos(List<Servico> servicos) {
        this.servicos = servicos;
    }

    @Override
    public void onStart() {
        super.onStart();
        Window window = getDialog().getWindow();
        WindowManager.LayoutParams windowParams = window.getAttributes();
        windowParams.flags = WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(windowParams);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.dialog_servicos, container, false);
        ButterKnife.bind(this, view);
        initDialog();
        return view;
    }

    private void initDialog() {
        FlexboxLayoutManager layoutManager = new FlexboxLayoutManager(getActivity());
        layoutManager.setFlexDirection(FlexDirection.ROW);
        layoutManager.setJustifyContent(JustifyContent.SPACE_EVENLY);
        rv_servicos.setLayoutManager(layoutManager);
        rv_servicos.setAdapter(new ServicoAdapter(getActivity(), servicos, DialogServicos.this));
    }

    @BindView(R.id.rv_servicos)
    RecyclerView rv_servicos;

    @BindView(R.id.tv_titulo)
    TextView tv_titulo;

    @BindView(R.id.tb_subtitulo)
    TextView tv_hintCategoria;

}
