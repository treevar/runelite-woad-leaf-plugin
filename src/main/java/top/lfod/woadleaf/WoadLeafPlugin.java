//Copyright (c) 2026 Treevar
//MIT License
package top.lfod.woadleaf;

import java.util.List;
import java.util.ArrayList;

import javax.annotation.Nullable;
import javax.inject.Inject;

import net.runelite.client.eventbus.Subscribe;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.callback.ClientThread;

@Slf4j
@PluginDescriptor(
	name = "Easier Woad Leaf",
	description = "Only shows the '20 coins' option when buying woad leaves",
	tags = "dialog, woad, woad-leaf"
)
public class WoadLeafPlugin extends Plugin {
	public static final int WOAD_WIDGET_ID = InterfaceID.Chatmenu.OPTIONS;
	public static final int START_Y_POS = 92;
	public static final String LOG_TAG = "[WoadLeaf]";
	public static final DialogRule[] DIALOG_RULES = new DialogRule[]{
		new DialogRule(
			WOAD_WIDGET_ID, 
			List.of("Yes please, I need woad leaves."), 
			List.of(1)
		),
		new DialogRule(
			WOAD_WIDGET_ID, 
			List.of("How about five coins?", "How about ten coins?", "How about 15 coins?", "How about 20 coins?"), 
			List.of(4)
		)
	};

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Override
	protected void startUp() throws Exception{
		log.debug("Woad Leaf Plugin Started");
	}

	@Override
	protected void shutDown() throws Exception{
		log.debug("Woad Leaf Plugin Stopped");
	}

	//get lis t of children text
	@Nullable
	public static ArrayList<String> getChildText(Widget[] widgets, boolean includeHidden){
		if(widgets.length == 0){ return null; }
		ArrayList<String> texts = new ArrayList<>();
		String widgetStr = "";
		for(int i = 0; i < widgets.length; ++i){
			widgetStr = widgets[i].getText();
			if(widgetStr.length() > 0){
				if(!includeHidden && widgets[i].isHidden()){ continue; }
				texts.add(widgetStr);
			}
		}
		if(texts.size() == 0){ return null; }
		return texts;
	}

	@Nullable
	public static ArrayList<String> getChildText(Widget[] widgets){
		return getChildText(widgets, true);
	}

	//Reorder elems starting from bottom of widget
	protected void reorderElems(DialogRule rule, Widget[] children){
		int curYPos = START_Y_POS;
		for(int i = rule.shownIndices.size() - 1; i >= 0; --i){
			int curIdx = rule.shownIndices.get(i);
			log.debug(LOG_TAG + " Moving child " + curIdx + " from " + children[curIdx].getOriginalY() + " to " + curYPos);
			children[curIdx].setOriginalY(curYPos);
			curYPos -= children[curIdx].getHeight(); //FIX: Only works if all the children have the same height
			children[curIdx].revalidate();
		}
	}

	protected void hideTextElems(DialogRule rule, Widget[] children, boolean hideHeader){
		for(int i = hideHeader ? 0 : 1; i < children.length; ++i){
			if(rule.shownIndices.contains(i)){ continue; }
			//Hide other text options
			if(children[i].getFontId() < 0){ continue; } //Skip non text elements
			children[i].setHidden(true);
			children[i].setOnKeyListener((Object[]) null);
		}
	}

	protected void hideTextElems(DialogRule rule, Widget[] children){
		this.hideTextElems(rule, children, false);
	}

	protected boolean processDialogRule(DialogRule rule, Widget[] children, List<String> childText){
		if(children == null){ return false; }

		if(!rule.matchesChildText(childText)){ return false; }

		log.debug(LOG_TAG + " Processing rule " + rule.hashCode());

		this.hideTextElems(rule, children);
		this.reorderElems(rule, children);
		
		return true;
	}

	@Subscribe
	public void onWidgetLoaded(WidgetLoaded widget){
		if(widget.getGroupId() != InterfaceID.CHATMENU){ return; }
		
        Widget optionsContainer = client.getWidget(WOAD_WIDGET_ID);
		if(optionsContainer == null){ return; }

		//Invoke at tick end as the options are not currently added
		this.clientThread.invokeAtTickEnd(() -> {
			Widget[] children = optionsContainer.getChildren();
			if(children == null){ return; }

			List<String> childText = getChildText(children);
			
			for(int i = 0; i < DIALOG_RULES.length; ++i){
				//Only process the first matched rule
				if(this.processDialogRule(DIALOG_RULES[i], children, childText)) { break; }
			}
		});
	}
}
