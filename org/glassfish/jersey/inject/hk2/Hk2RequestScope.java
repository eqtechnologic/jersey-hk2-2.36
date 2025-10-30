/*     */ package org.glassfish.jersey.inject.hk2;
/*     */ 
/*     */ import java.util.HashMap;
/*     */ import java.util.HashSet;
/*     */ import java.util.Map;
/*     */ import java.util.concurrent.atomic.AtomicInteger;
/*     */ import java.util.logging.Level;
/*     */ import java.util.logging.Logger;
/*     */ import org.glassfish.jersey.internal.guava.Preconditions;
/*     */ import org.glassfish.jersey.internal.inject.ForeignDescriptor;
/*     */ import org.glassfish.jersey.internal.util.ExtendedLogger;
/*     */ import org.glassfish.jersey.internal.util.LazyUid;
/*     */ import org.glassfish.jersey.process.internal.RequestContext;
/*     */ import org.glassfish.jersey.process.internal.RequestScope;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class Hk2RequestScope
/*     */   extends RequestScope
/*     */ {
/*     */   public RequestContext createContext() {
/*  37 */     return new Instance();
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   public static final class Instance
/*     */     implements RequestContext
/*     */   {
/*  45 */     private static final ExtendedLogger logger = new ExtendedLogger(Logger.getLogger(Instance.class.getName()), Level.FINEST);
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  53 */     private final LazyUid id = new LazyUid();
/*     */ 
/*     */ 
/*     */     
/*     */     private final Map<ForeignDescriptor, Object> store;
/*     */ 
/*     */ 
/*     */     
/*     */     private final AtomicInteger referenceCounter;
/*     */ 
/*     */ 
/*     */     
/*     */     private Instance() {
/*  66 */       this.store = new HashMap<>();
/*  67 */       this.referenceCounter = new AtomicInteger(1);
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public Instance getReference() {
/*  81 */       this.referenceCounter.incrementAndGet();
/*  82 */       return this;
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public <T> T get(ForeignDescriptor descriptor) {
/*  94 */       return (T)this.store.get(descriptor);
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public <T> T put(ForeignDescriptor descriptor, T value) {
/* 108 */       Preconditions.checkState(!this.store.containsKey(descriptor), "An instance for the descriptor %s was already seeded in this scope. Old instance: %s New instance: %s", new Object[] { descriptor, this.store
/*     */ 
/*     */             
/* 111 */             .get(descriptor), value });
/*     */ 
/*     */       
/* 114 */       return (T)this.store.put(descriptor, value);
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public <T> void remove(ForeignDescriptor descriptor) {
/* 124 */       T removed = (T)this.store.remove(descriptor);
/* 125 */       if (removed != null) {
/* 126 */         descriptor.dispose(removed);
/*     */       }
/*     */     }
/*     */     
/*     */     public boolean contains(ForeignDescriptor provider) {
/* 131 */       return this.store.containsKey(provider);
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*     */     public void release() {
/* 141 */       if (this.referenceCounter.decrementAndGet() < 1) {
/*     */         try {
/* 143 */           (new HashSet(this.store.keySet())).forEach(this::remove);
/*     */         } finally {
/* 145 */           logger.debugLog("Released scope instance {0}", new Object[] { this });
/*     */         } 
/*     */       }
/*     */     }
/*     */ 
/*     */     
/*     */     public String toString() {
/* 152 */       return "Instance{id=" + this.id + ", referenceCounter=" + this.referenceCounter + ", store size=" + this.store
/*     */ 
/*     */         
/* 155 */         .size() + '}';
/*     */     }
/*     */   }
/*     */ }


/* Location:              D:\ADA24_03\ada\target\build\ReleaseKit\BaseAddOnModules\eQubeADA-4.0.0.23-SNAPSHOT\Server\Installable\lib\jakarta\thirdPartyLib\jersey-hk2-2.36.jar!\org\glassfish\jersey\inject\hk2\Hk2RequestScope.class
 * Java compiler version: 8 (52.0)
 * JD-Core Version:       1.1.3
 */