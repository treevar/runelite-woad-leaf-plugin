package top.lfod.woadleaf;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class WoadLeafPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(WoadLeafPlugin.class);
		RuneLite.main(args);
	}
}