//Copyright (c) 2026 Treevar
//MIT License
package top.lfod.woadleaf;

import java.util.List;

public class DialogRule {
    public int widgetID;
    public List<String> childText; //Text to match
    public List<Integer> shownIndices; //Child indices to show

    public DialogRule(int widgetId, List<String> childText, List<Integer> shownIndicies){
        this.widgetID = widgetId;
        this.childText = childText;
        this.shownIndices = shownIndicies;
    }

    public boolean matchesChildText(List<String> childText){
        if(childText == null || childText.size() == 0){ return false; }
        // Check if every one of our childText is in the children
        for(int i = 0; i < this.childText.size(); ++i){
            if(!childText.contains(this.childText.get(i))){ return false; }
        }
        return true;
    }
}
