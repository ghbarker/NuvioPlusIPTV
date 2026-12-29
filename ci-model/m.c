#define _GNU_SOURCE
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <pthread.h>
#include <sys/mman.h>
#include <time.h>
#include <unistd.h>
#include <fcntl.h>
static double now(){struct timespec t;clock_gettime(CLOCK_MONOTONIC,&t);return t.tv_sec*1e3+t.tv_nsec/1e6;}
static volatile int run=1, sampling=0; static int mode;
static double fmax_idle=0,fmax_samp=0; static long over2_idle=0,over2_samp=0,n_idle=0,n_samp=0;
static void* frame(void*a){ // a thread that maps, touches and unmaps a little memory, like an allocator or decoder does
  while(run){ double t=now(); int s=sampling;
    char*p=mmap(0,256<<10,PROT_READ|PROT_WRITE,MAP_PRIVATE|MAP_ANONYMOUS,-1,0);
    for(int i=0;i<(256<<10);i+=4096)p[i]=1; munmap(p,256<<10);
    double d=now()-t; if(s||sampling){ if(d>fmax_samp)fmax_samp=d; n_samp++; if(d>2)over2_samp++;} else { if(d>fmax_idle)fmax_idle=d; n_idle++; if(d>2)over2_idle++; }
    usleep(2000);} return 0;}
static double readall(const char*f){ static char buf[1<<16]; double t=now(); int fd=open(f,O_RDONLY); while(read(fd,buf,sizeof buf)>0); close(fd); return now()-t;}
int main(int c,char**v){ int mb=atoi(v[1]), maps=atoi(v[2]); mode=atoi(v[3]);
  size_t each=((size_t)mb<<20)/maps; each&=~4095UL;
  for(int i=0;i<maps;i++){ char*p=mmap(0,each+4096,PROT_READ|PROT_WRITE,MAP_PRIVATE|MAP_ANONYMOUS,-1,0);
    mprotect(p+each,4096,PROT_NONE); // keeps mappings from merging
    for(size_t j=0;j<each;j+=4096)p[j]=1; }
  pthread_t th; pthread_create(&th,0,frame,0); usleep(500000);
  double sum=0,mx=0; int R=20;
  for(int r=0;r<R;r++){ sampling=1; double d=readall(mode?"/proc/self/smaps":"/proc/self/status"); sampling=0; sum+=d; if(d>mx)mx=d; usleep(200000);}
  run=0; pthread_join(th,0);
  printf("%4d MB %5d maps %-6s read avg %7.2f ms max %7.2f | other thread worst step: idle %5.2f ms, during read %6.2f ms (steps over 2 ms during reads: %ld of %ld)\n",mb,maps,mode?"smaps":"status",sum/R,mx,fmax_idle,fmax_samp,over2_samp,n_samp);
}
