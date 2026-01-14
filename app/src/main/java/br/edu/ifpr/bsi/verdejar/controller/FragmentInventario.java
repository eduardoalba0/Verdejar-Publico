package br.edu.ifpr.bsi.verdejar.controller;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.List;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.adapters.InventarioTabAdapter;
import br.edu.ifpr.bsi.verdejar.adapters.SolicitacoesTabAdapter;
import br.edu.ifpr.bsi.verdejar.dao.ArvoreDAO;
import br.edu.ifpr.bsi.verdejar.dao.SolicitacaoDAO;
import br.edu.ifpr.bsi.verdejar.dao.SoloDAO;
import br.edu.ifpr.bsi.verdejar.helpers.FirebaseHelper;
import br.edu.ifpr.bsi.verdejar.model.Arvore;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import br.edu.ifpr.bsi.verdejar.model.Solo;
import br.edu.ifpr.bsi.verdejar.model.Usuario;
import butterknife.BindView;
import butterknife.ButterKnife;

public class FragmentInventario extends Fragment {

    private FirebaseHelper helper;
    List<Arvore> arvores = new ArrayList<>();
    List<Solo> solos = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_inventario, container, false);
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

        List<Task<?>> tasks = new ArrayList<>();
        tasks.add(new ArvoreDAO(getActivity()).getAll().addOnSuccessListener(getActivity(), o -> arvores = o.toObjects(Arvore.class)));
        tasks.add(new SoloDAO(getActivity()).getAll().addOnSuccessListener(getActivity(), o -> solos = o.toObjects(Solo.class)));

        Tasks.whenAllComplete(tasks).addOnSuccessListener(getActivity(), o -> {
            InventarioTabAdapter adapter = new InventarioTabAdapter(getChildFragmentManager(), arvores, solos);
            pager_inventario.setAdapter(adapter);
            tab_inventario.setupWithViewPager(pager_inventario);
            tab_inventario.getTabAt(0).setText(R.string.str_arvores);
            tab_inventario.getTabAt(1).setText(R.string.str_solos_disponiveis);
        });

    }

    @BindView(R.id.img_usuario)
    ImageView img_usuario;
    @BindView(R.id.bt_usuario)
    TextInputLayout bt_usuario;
    @BindView(R.id.edt_usuario)
    TextInputEditText edt_usuario;
    @BindView(R.id.pager_inventario)
    ViewPager pager_inventario;
    @BindView(R.id.tab_inventario)
    TabLayout tab_inventario;
}
