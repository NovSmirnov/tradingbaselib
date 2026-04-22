package org.smirnovav.tradinglib.securities.contextinterfaces;

import org.smirnovav.tradinglib.securities.Security;

@FunctionalInterface
public interface SecurityOperator {
    Security getSecurity();
}
