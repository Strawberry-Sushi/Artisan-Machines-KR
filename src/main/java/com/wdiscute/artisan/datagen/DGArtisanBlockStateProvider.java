package com.wdiscute.artisan.datagen;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.wdiscute.artisan.Artisan;
import com.wdiscute.artisan.machines.AbstractMachineBlock;
import com.wdiscute.artisan.machines.AbstractTallMachineBlock;
import com.wdiscute.artisan.registry.ArtisanBlocks;
import net.minecraft.core.Direction;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;

public class DGArtisanBlockStateProvider extends BlockStateProvider
{
    final ExistingFileHelper existingFileHelper;

    public DGArtisanBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper)
    {
        super(output, Artisan.MOD_ID, existingFileHelper);
        this.existingFileHelper = existingFileHelper;
    }

    @Override
    protected void registerStatesAndModels()
    {
        simpleBlock(ArtisanBlocks.HOPPER.get(), models().getExistingFile(Artisan.rl("block/hopper")));
        simpleBlock(ArtisanBlocks.MINI_HOPPER.get(), models().getExistingFile(Artisan.rl("block/mini_hopper")));

        ArtisanBlocks.BLOCKS.getEntries().stream().filter(o -> o.get() instanceof AbstractMachineBlock).forEach(o -> machine(o.get(), o.getId().getPath()));
    }

    private void machine(Block block, String name)
    {
        getVariantBuilder(block).forAllStates(bs ->
        {
            //tapper has one model for every state
            String model = name;
            if (block != ArtisanBlocks.TAPPER.get())
                model = name + "_" + bs.getValue(AbstractMachineBlock.STATE).getSerializedName();

            if (block instanceof AbstractTallMachineBlock)
                model += bs.getValue(AbstractTallMachineBlock.HALF).equals(DoubleBlockHalf.UPPER) ? "_upper" : "_lower";

            ModelFile file = models().getExistingFile(Artisan.rl("block/" + model));
            if (bs.getValue(AbstractMachineBlock.UPGRADED))
                file = upgraded(model, file);

            return ConfiguredModel.builder()
                    .modelFile(file)
                    .rotationY(rotation(bs))
                    .build();
        });
    }

    private int rotation(BlockState bs)
    {
        Direction facing = bs.getValue(AbstractMachineBlock.FACING);
        if (facing.equals(Direction.EAST)) return 90;
        if (facing.equals(Direction.SOUTH)) return 180;
        if (facing.equals(Direction.WEST)) return 270;
        return 0;
    }

    private ModelFile upgraded(String model, ModelFile normal)
    {
        ResourceLocation rl = Artisan.rl("block/" + model + "_upgraded");

        //hand made upgraded model
        if (existingFileHelper.exists(rl, PackType.CLIENT_RESOURCES, ".json", "models"))
            return models().getExistingFile(rl);

        //normal model with every texture that has an _upgraded version swapped
        BlockModelBuilder builder = null;
        for (Map.Entry<String, String> entry : textures(model).entrySet())
        {
            if (entry.getValue().startsWith("#")) continue;

            ResourceLocation texture = ResourceLocation.parse(entry.getValue() + "_upgraded");
            if (!existingFileHelper.exists(texture, PackType.CLIENT_RESOURCES, ".png", "textures")) continue;

            if (builder == null)
                builder = models().withExistingParent(model + "_upgraded", Artisan.rl("block/" + model));
            builder.texture(entry.getKey(), texture);
        }

        if (builder == null) return normal;
        return builder;
    }

    private Map<String, String> textures(String model)
    {
        Map<String, String> map = new HashMap<>();
        try (Reader reader = existingFileHelper.getResource(Artisan.rl("block/" + model), PackType.CLIENT_RESOURCES, ".json", "models").openAsReader())
        {
            JsonObject textures = JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("textures");
            textures.entrySet().forEach(o -> map.put(o.getKey(), o.getValue().getAsString()));
        }
        catch (IOException e)
        {
            throw new RuntimeException(e);
        }
        return map;
    }
}
