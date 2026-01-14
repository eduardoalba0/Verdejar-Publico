package br.edu.ifpr.bsi.verdejar.controller;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.transition.Transition;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;

import androidx.annotation.Nullable;
import androidx.core.app.ActivityOptionsCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager.widget.ViewPager;
import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.adapters.SolicitacaoVisualizarTabAdapter;
import br.edu.ifpr.bsi.verdejar.dao.SolicitacaoDAO;
import br.edu.ifpr.bsi.verdejar.helpers.FirebaseHelper;
import br.edu.ifpr.bsi.verdejar.helpers.SharedPreferencesHelper;
import br.edu.ifpr.bsi.verdejar.helpers.TransitionHelper;
import br.edu.ifpr.bsi.verdejar.model.Aviso;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_NORMAL;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_PENDENTE;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_PENDENTE_SEM_AVALIACAO;
import static br.edu.ifpr.bsi.verdejar.model.Solicitacao.STYLE_SEM_AVALIACAO;

public class ActivitySolicitacaoVisualizar extends FragmentActivity implements View.OnClickListener {

    private int estilo;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_solicitacao_visualizar);
        ButterKnife.bind(this, this);
        getSolicitacao();
        startAnimation();
    }

    @OnClick(R.id.bt_offline)
    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.bt_offline:
                Snackbar.make(pager_solicitacao, R.string.str_dica_modo_offline,
                        BaseTransientBottomBar.LENGTH_LONG)
                        .setBackgroundTint(getResources().getColor(R.color.ms_black_87_opacity))
                        .setTextColor(getResources().getColor(R.color.ms_white))
                        .show();
                break;
        }
    }

    public void getSolicitacao() {
        Solicitacao solicitacao = (Solicitacao) getIntent().getSerializableExtra("Solicitacao");
        estilo = getIntent().getIntExtra("Estilo", STYLE_NORMAL);
        if (solicitacao == null) {
            Aviso aviso = (Aviso) getIntent().getSerializableExtra("Aviso");
            if (aviso != null)
                if (aviso.getSolicitacao_ID() != null && !aviso.getSolicitacao_ID().isEmpty()) {
                    solicitacao = new Solicitacao();
                    solicitacao.set_ID(aviso.getSolicitacao_ID());
                    new SolicitacaoDAO(this).get(solicitacao)
                    .addOnFailureListener(this, e -> chamarActivity(ActivityOverview.class))
                    .addOnSuccessListener(this, documentSnapshot -> initTabLayout(documentSnapshot.toObject(Solicitacao.class)));
                } else {
                    chamarActivity(ActivityOverview.class);
                    finish();
            }
        } else initTabLayout(solicitacao);

    }

    public void initTabLayout(Solicitacao solicitacao) {
        if (!solicitacao.isConcluida())
            if (estilo == STYLE_PENDENTE)
                estilo = STYLE_PENDENTE_SEM_AVALIACAO;
            else estilo = STYLE_SEM_AVALIACAO;

        pager_solicitacao.setAdapter(new SolicitacaoVisualizarTabAdapter(getSupportFragmentManager(), solicitacao, estilo));
        tabs_solicitacao.setupWithViewPager(pager_solicitacao);

        tabs_solicitacao.getTabAt(0).setText(R.string.str_dados_solicitacao);

        if (estilo != STYLE_SEM_AVALIACAO && estilo != STYLE_PENDENTE_SEM_AVALIACAO)
            tabs_solicitacao.getTabAt(1).setText(R.string.str_avaliacao);


    }


    public void startAnimation() {
        Transition t = TransitionHelper.inflateExplodeTransition(1500);
        getWindow().setEnterTransition(t);
    }

    public <T> void chamarActivity(Class<T> activity) {
        Intent intent = new Intent(ActivitySolicitacaoVisualizar.this, activity);
        intent.putExtra("Tab", 2);
        ActivityOptionsCompat options = ActivityOptionsCompat.
                makeSceneTransitionAnimation(ActivitySolicitacaoVisualizar.this, tabs_solicitacao, "splash_transition");
        startActivity(intent, options.toBundle());
        finish();
    }

    @Override
    public void onBackPressed() {
        chamarActivity(ActivityOverview.class);
    }

    @BindView(R.id.pager_solicitacao)
    ViewPager pager_solicitacao;

    @BindView(R.id.tab_solicitacao)
    TabLayout tabs_solicitacao;

    @BindView(R.id.bt_offline)
    MaterialButton bt_offline;
}