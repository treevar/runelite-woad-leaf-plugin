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
import net.runelite.api.GameState;
import net.runelite.api.events.ClientTick;
import net.runelite.api.widgets.Widget;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Easier Woad Leaf",
	description = "Only shows the '20 coins' option when buying woad leaves",
	tags = "dialog, woad, woad-leaf"
)
public class WoadLeafPlugin extends Plugin
{
	public static final int WOAD_WIDGET_ID = 14352385;
	public static final int START_Y_POS = 92;
	public static final DialogRule[] DIALOG_RULES = new DialogRule[]{
		new DialogRule(
			WOAD_WIDGET_ID, 
			List.of("Yes please, I need woad leaves.", "Sorry, but I'm not interested."), 
			List.of(1)
		),
		new DialogRule(
			WOAD_WIDGET_ID, 
			List.of("How about five coins?", "How about ten coins?", "How about 15 coins?", "How about 20 coins?"), 
			List.of(4)
		)
	};

	private Widget lastProcessedWidget;

	@Inject
	private Client client;

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Woad Leaf Plugin Started");
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.debug("Woad Leaf Plugin Stopped");
	}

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

	protected boolean processDiagRule(DialogRule rule){
		Widget widget = client.getWidget(rule.widgetID);
		if(widget == null){ 
			this.lastProcessedWidget = null;
			return false; 
		}
		if(widget == this.lastProcessedWidget){ return true; }

		Widget[] children = widget.getChildren();
		if(children == null){ return false; }

		List<String> childText = getChildText(children);
		if(!rule.matchesChildText(childText)){ return false; }

		log.debug("Processing rule " + rule.hashCode());

		for(int i = 0; i < children.length; ++i){
			if(rule.shownIndicies.contains(i)){ continue; }
			//Hide other options
			children[i].setHidden(true);
			children[i].setOnKeyListener((Object[]) null);
		}

		//Reorder shown elems
		int curYPos = START_Y_POS;
		for(int i = rule.shownIndicies.size() - 1; i >= 0; --i){
			int curIdx = rule.shownIndicies.get(i);
			log.debug("Moving child " + curIdx + " from " + children[curIdx].getOriginalY() + " to " + curYPos);
			children[curIdx].setOriginalY(curYPos);
			curYPos -= children[curIdx].getHeight();
			children[curIdx].revalidate();
		}
		this.lastProcessedWidget = widget;
		return true;
	}

	@Subscribe
	public void onClientTick(ClientTick clientTick){
		if(client.getGameState() != GameState.LOGGED_IN){ return; }
		for(int i = 0; i < DIALOG_RULES.length; ++i){
			if(this.processDiagRule(DIALOG_RULES[i])) { break; }
		}
	}
}
