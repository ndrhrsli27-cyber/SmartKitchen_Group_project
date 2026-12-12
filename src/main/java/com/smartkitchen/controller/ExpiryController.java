package com.smartkitchen.controller;

import com.smartkitchen.dao.ItemDAO;
import com.smartkitchen.model.Item;
import com.smartkitchen.model.Urgency;
import com.smartkitchen.model.User;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Groups items by urgency for the Expiry Alerts screen. */
public class ExpiryController {
    private final User user;
    private final ItemDAO itemDao = new ItemDAO();

    public ExpiryController(User user) {
        this.user = user;
    }

    /** Expired, within 3 days and within 7 days, in that order. Fresh items are left out. */
    public Map<Urgency, List<Item>> getAlertGroups() {
        Map<Urgency, List<Item>> groups = new LinkedHashMap<>();
        groups.put(Urgency.EXPIRED, new ArrayList<>());
        groups.put(Urgency.WITHIN_3_DAYS, new ArrayList<>());
        groups.put(Urgency.WITHIN_7_DAYS, new ArrayList<>());
        for (Item item : itemDao.findByUser(user.getUserId(), null)) {
            List<Item> group = groups.get(item.getUrgency());
            if (group != null) {
                group.add(item);
            }
        }
        return groups;
    }
}
