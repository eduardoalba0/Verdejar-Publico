package br.edu.ifpr.bsi.verdejar.controller;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.content.IntentSender;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.common.api.CommonStatusCodes;
import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.LocationSettingsResponse;
import com.google.android.gms.location.LocationSettingsStates;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.snackbar.BaseTransientBottomBar;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.common.collect.MapMaker;
import com.google.gson.Gson;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import br.edu.ifpr.bsi.verdejar.R;
import br.edu.ifpr.bsi.verdejar.adapters.SolicitacoesAdapter;
import br.edu.ifpr.bsi.verdejar.dao.ArvoreDAO;
import br.edu.ifpr.bsi.verdejar.dao.ServicoDAO;
import br.edu.ifpr.bsi.verdejar.dao.SolicitacaoDAO;
import br.edu.ifpr.bsi.verdejar.dao.SoloDAO;
import br.edu.ifpr.bsi.verdejar.helpers.FirebaseHelper;
import br.edu.ifpr.bsi.verdejar.helpers.SharedPreferencesHelper;
import br.edu.ifpr.bsi.verdejar.helpers.ViewModelsHelper;
import br.edu.ifpr.bsi.verdejar.model.Arvore;
import br.edu.ifpr.bsi.verdejar.model.Servico;
import br.edu.ifpr.bsi.verdejar.model.Solicitacao;
import br.edu.ifpr.bsi.verdejar.model.Solo;
import br.edu.ifpr.bsi.verdejar.model.Usuario;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import cn.pedant.SweetAlert.SweetAlertDialog;
import permissions.dispatcher.NeedsPermission;
import permissions.dispatcher.OnNeverAskAgain;
import permissions.dispatcher.OnPermissionDenied;
import permissions.dispatcher.OnShowRationale;
import permissions.dispatcher.PermissionRequest;
import permissions.dispatcher.RuntimePermissions;

@RuntimePermissions
public class FragmentInicio extends Fragment implements View.OnClickListener, OnFailureListener, OnSuccessListener<LocationSettingsResponse> {

    public static final int RC_LOCAL = 111;

    private RecyclerView.Adapter adapterUltimas;
    private RecyclerView.Adapter adapterPendentes;

    private FirebaseHelper helper;
    private ViewModelsHelper viewModel;
    private List<Solicitacao> solicitacoes;
    private List<Solicitacao> everySolicitacoes;

    private GoogleMap map_view;
    private Marker map_marker;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_inicio, container, false);
        ButterKnife.bind(this, view);
        helper = new FirebaseHelper(getActivity());
        preencherCampos();
        initRecyclerView();
        initMap();
        initMarkers();
        return view;
    }

    @OnClick({R.id.img_usuario, R.id.bt_usuario, R.id.edt_usuario, R.id.card_perfil})
    @Override
    public void onClick(View view) {
        ActivityOverview activity = (ActivityOverview) getActivity();
        switch (view.getId()) {
            case R.id.img_usuario:
            case R.id.bt_usuario:
            case R.id.edt_usuario:
            case R.id.card_perfil:
                activity.trocarPagina(3);
                break;
        }
    }

    @NeedsPermission({Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void updateLocation() {
        map_view.setMyLocationEnabled(true);
        map_view.getUiSettings().setMyLocationButtonEnabled(true);
        LocationSettingsRequest.Builder builder = new LocationSettingsRequest.Builder()
                .addLocationRequest(LocationRequest.create()
                        .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY)
                        .setInterval(2000)
                        .setFastestInterval(2000));
        LocationServices
                .getSettingsClient(getActivity())
                .checkLocationSettings(builder.build())
                .addOnSuccessListener(getActivity(), this)
                .addOnFailureListener(getActivity(), this);
    }

    @Override
    public void onSuccess(LocationSettingsResponse locationSettingsResponse) {
        LocationSettingsStates status = locationSettingsResponse.getLocationSettingsStates();
        if (status.isLocationPresent()) {
            FusedLocationProviderClient locationProvider = LocationServices.getFusedLocationProviderClient(getActivity());
            locationProvider.getLastLocation().addOnSuccessListener(getActivity(), location -> {
                if (location != null) {
                    map_view.moveCamera(CameraUpdateFactory
                            .newLatLngZoom(new LatLng(location.getLatitude(), location.getLongitude()), 14f));
                }
            });
        }
    }

    @Override
    public void onFailure(@NonNull Exception e) {
        int statusCode = ((ApiException) e).getStatusCode();
        if (statusCode == CommonStatusCodes.RESOLUTION_REQUIRED)
            try {
                ResolvableApiException resolvable = (ResolvableApiException) e;
                startIntentSenderForResult(resolvable.getResolution().getIntentSender(),
                        RC_LOCAL,
                        null,
                        0,
                        0,
                        0,
                        null);
            } catch (IntentSender.SendIntentException sendEx) {
            }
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

    private void initRecyclerView() {
        viewModel = new ViewModelProvider(getActivity(), new ViewModelProvider.AndroidViewModelFactory(getActivity().getApplication())).get(ViewModelsHelper.class);
        SharedPreferencesHelper sharedPreferences = new SharedPreferencesHelper(getActivity());
        List<Solicitacao> listPendentes = sharedPreferences.getSolicitaoes();
        if (listPendentes.size() <= 0)
            card_pendentes.setVisibility(View.GONE);
        else {
            adapterPendentes = new SolicitacoesAdapter(getActivity(), listPendentes, Solicitacao.STYLE_PENDENTE);
            card_pendentes.setVisibility(View.VISIBLE);
            rv_pendentes.setLayoutManager(new GridLayoutManager(getActivity(), 1, GridLayoutManager.VERTICAL, false));
            rv_pendentes.setAdapter(adapterPendentes);
        }

        viewModel.getSolicitacoes().observe(getActivity(), o -> {
            if (solicitacoes == null) {
                solicitacoes = o;
            }
            if (adapterUltimas == null) {
                adapterUltimas = new SolicitacoesAdapter(getActivity(), solicitacoes);
                rv_ultimas.setLayoutManager(new GridLayoutManager(getActivity(), 1, GridLayoutManager.VERTICAL, false));
                rv_ultimas.setAdapter(adapterUltimas);
            } else {
                solicitacoes = o;
                adapterUltimas.notifyDataSetChanged();
            }

            if (solicitacoes.size() <= 0) {
                card_ultimas.setVisibility(View.GONE);
            } else {
                card_ultimas.setVisibility(View.VISIBLE);
            }

        });

    }


    public void initMap() {
        SupportMapFragment mapFragment = (SupportMapFragment) this.getChildFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(googleMap -> {
            map_view = googleMap;
            map_view.setMapType(GoogleMap.MAP_TYPE_NORMAL);
            map_view.moveCamera(CameraUpdateFactory
                    .newLatLngZoom(new LatLng(-26.484335, -51.991754), 14f));

            map_view.setOnMyLocationButtonClickListener(() -> {
                FragmentInicioPermissionsDispatcher.updateLocationWithPermissionCheck(this);
                return true;
            });
            map_view.setOnMarkerClickListener(marker -> {
                Snackbar snack = Snackbar.make(getView(), marker.getSnippet(), BaseTransientBottomBar.LENGTH_LONG)
                        .setTextColor(getResources().getColor(R.color.ms_white));
                TextView tv = (TextView) snack.getView().findViewById(R.id.snackbar_text);
                tv.setMaxLines(3);
                snack.show();
                return false;
            });
            FragmentInicioPermissionsDispatcher.updateLocationWithPermissionCheck(this);
        });
    }

    public void initMarkers() {
        new SolicitacaoDAO(getActivity()).getEvery().addOnSuccessListener(getActivity(), o -> {
            everySolicitacoes = o.toObjects(Solicitacao.class);
            map_view.clear();
            for (Solicitacao solicitacao : everySolicitacoes) {
                new ArvoreDAO(getActivity()).get(new Arvore(solicitacao.getArvore_ID())).addOnSuccessListener(getActivity(), p -> {
                    new ServicoDAO(getActivity()).get(new Servico(solicitacao.getServico_ID())).addOnSuccessListener(getActivity(), q -> {
                        new SoloDAO(getActivity()).get(new Solo(solicitacao.getSolo_ID())).addOnSuccessListener(getActivity(), r -> {
                            solicitacao.setArvore(p.toObject(Arvore.class));
                            solicitacao.setServico(q.toObject(Servico.class));
                            solicitacao.setSolo(r.toObject(Solo.class));
                            map_marker = map_view.addMarker(new MarkerOptions()
                                    .position(solicitacao.getLocalizacao().getLatLng())
                                    .snippet("Espécie: " + solicitacao.getArvore().getEspecie()
                                            + "\nSolo: " + solicitacao.getSolo().getDescricao()
                                            + "\nServiço: " + solicitacao.getServico().getDescricao())
                                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
                        });
                    });
                });
            }
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == Activity.RESULT_OK) {
            switch (requestCode) {
                case RC_LOCAL:
                    FragmentInicioPermissionsDispatcher.updateLocationWithPermissionCheck(this);
                    break;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        FragmentInicioPermissionsDispatcher.onRequestPermissionsResult(this, requestCode, grantResults);
    }

    @OnShowRationale({Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void showRationale(PermissionRequest request) {
        new SweetAlertDialog(getActivity(), SweetAlertDialog.WARNING_TYPE)
                .setContentText(getString(R.string.str_rationale))
                .setCancelButton(R.string.str_cancelar, Dialog::dismiss)
                .setConfirmButton(R.string.str_confirmar, sweetAlertDialog -> {
                    request.proceed();
                    sweetAlertDialog.dismiss();
                })
                .show();
    }

    @OnPermissionDenied({Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void onPermissionDenied() {
        FragmentInicioPermissionsDispatcher.updateLocationWithPermissionCheck(this);
    }

    @OnNeverAskAgain({Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION})
    public void onNeverAskAgain() {
        new SweetAlertDialog(getActivity(), SweetAlertDialog.WARNING_TYPE)
                .setContentText(getString(R.string.str_never_ask_gps))
                .setCancelButton(R.string.str_cancelar, Dialog::dismiss)
                .setConfirmButton(R.string.str_confirmar, sweetAlertDialog -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", getActivity().getPackageName(), null);
                    intent.setData(uri);
                    sweetAlertDialog.dismiss();
                    startActivity(intent);
                })
                .show();
    }

    @BindView(R.id.img_usuario)
    ImageView img_usuario;
    @BindView(R.id.bt_usuario)
    TextInputLayout bt_usuario;
    @BindView(R.id.edt_usuario)
    TextInputEditText edt_usuario;
    @BindView(R.id.card_map)
    MaterialCardView card_map;
    @BindView(R.id.card_pendentes)
    MaterialCardView card_pendentes;
    @BindView(R.id.card_ultimas)
    MaterialCardView card_ultimas;
    @BindView(R.id.rv_pendentes)
    RecyclerView rv_pendentes;
    @BindView(R.id.rv_ultimas)
    RecyclerView rv_ultimas;

}
