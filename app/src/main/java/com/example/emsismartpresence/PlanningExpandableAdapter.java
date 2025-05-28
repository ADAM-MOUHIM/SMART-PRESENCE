package com.example.emsismartpresence;

import android.content.Context;
import android.view.*;
import android.widget.*;
import java.util.*;

public class PlanningExpandableAdapter extends BaseExpandableListAdapter {

    private Context context;
    private List<String> jours;
    private Map<String, List<String>> planning;

    public PlanningExpandableAdapter(Context context, List<String> jours, Map<String, List<String>> planning) {
        this.context = context;
        this.jours = jours;
        this.planning = planning;
    }

    @Override
    public int getGroupCount() {
        return jours.size();
    }

    @Override
    public int getChildrenCount(int groupPosition) {
        return planning.get(jours.get(groupPosition)).size();
    }

    @Override
    public Object getGroup(int groupPosition) {
        return jours.get(groupPosition);
    }

    @Override
    public Object getChild(int groupPosition, int childPosition) {
        return planning.get(jours.get(groupPosition)).get(childPosition);
    }

    @Override
    public long getGroupId(int groupPosition) { return groupPosition; }

    @Override
    public long getChildId(int groupPosition, int childPosition) { return childPosition; }

    @Override
    public boolean hasStableIds() { return false; }

    @Override
    public View getGroupView(int groupPosition, boolean isExpanded, View convertView, ViewGroup parent) {
        String jour = (String) getGroup(groupPosition);
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(android.R.layout.simple_expandable_list_item_1, parent, false);
        }
        TextView text = convertView.findViewById(android.R.id.text1);
        text.setText(jour);
        return convertView;
    }

    @Override
    public View getChildView(int groupPosition, int childPosition, boolean isLastChild, View convertView, ViewGroup parent) {
        String cours = (String) getChild(groupPosition, childPosition);
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(android.R.layout.simple_list_item_1, parent, false);
        }
        TextView text = convertView.findViewById(android.R.id.text1);
        text.setText(cours);
        return convertView;
    }

    @Override
    public boolean isChildSelectable(int groupPosition, int childPosition) { return false; }
}
