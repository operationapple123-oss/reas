package net.orbital.accessor;

import java.util.UUID;

public interface OrbitalHookAccessor {
   void orbital$setRodUUID(UUID var1);

   UUID orbital$getRodUUID();

   void orbital$markForRemoval();
}
