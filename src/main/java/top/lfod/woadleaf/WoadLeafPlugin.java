//Copyright (c) 2026 Treevar
//MIT License
package top.lfod.woadleaf;

import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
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


}
