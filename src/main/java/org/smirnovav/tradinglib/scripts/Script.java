package org.smirnovav.tradinglib.scripts;

import org.smirnovav.tradinglib.securities.Context;
import org.smirnovav.tradinglib.securities.Security;

@FunctionalInterface
public interface Script {

    void execute(Context context, Security security);

}
