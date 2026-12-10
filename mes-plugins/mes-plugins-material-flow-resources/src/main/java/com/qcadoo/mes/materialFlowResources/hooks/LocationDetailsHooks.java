package com.qcadoo.mes.materialFlowResources.hooks;

import com.qcadoo.mes.materialFlowResources.constants.LocationFieldsMFR;
import com.qcadoo.mes.materialFlowResources.constants.StorageLocationFields;
import com.qcadoo.model.api.Entity;
import com.qcadoo.view.api.ViewDefinitionState;
import com.qcadoo.view.api.components.FormComponent;
import com.qcadoo.view.api.components.LookupComponent;
import com.qcadoo.view.api.components.lookup.FilterValueHolder;
import com.qcadoo.view.constants.QcadooViewConstants;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class LocationDetailsHooks {

    public void onBeforeRender(final ViewDefinitionState view) {
        FormComponent form = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);
        Entity location = form.getPersistedEntityWithIncludedFormValues();

        setStorageLocationLookupFilter(view, LocationFieldsMFR.TRANSFER_STORAGE_LOCATION, location);
        setStorageLocationLookupFilter(view, LocationFieldsMFR.INTERNAL_INBOUND_STORAGE_LOCATION, location);
    }

    private void setStorageLocationLookupFilter(final ViewDefinitionState view, final String reference, final Entity location) {
        LookupComponent storageLocationLookup = (LookupComponent) view.getComponentByReference(reference);

        FilterValueHolder filter = storageLocationLookup.getFilterValue();

        if (Objects.nonNull(location.getId())) {
            filter.put(StorageLocationFields.LOCATION, location.getId());
        }

        storageLocationLookup.setFilterValue(filter);
    }
}
