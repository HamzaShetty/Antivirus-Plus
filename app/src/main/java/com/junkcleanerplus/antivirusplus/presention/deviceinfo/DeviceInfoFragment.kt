package com.junkcleanerplus.antivirusplus.presention.deviceinfo

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.junkcleanerplus.antivirusplus.R
import com.junkcleanerplus.antivirusplus.databinding.FragmentDeviceInfoBinding

class DeviceInfoFragment : Fragment() {

    private var _binding: FragmentDeviceInfoBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDeviceInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupBackButton()
        displayDeviceInfo()
        setupCleanNowButton()
    }

    private fun setupBackButton() {
        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }
    }

    private fun displayDeviceInfo() {
        val context = requireContext()

        // Phone Information
        binding.tvModelValue.text = DeviceInfoHelper.getDeviceModel()
        binding.tvManufacturerValue.text = DeviceInfoHelper.getManufacturer()
        binding.tvAndroidVersionValue.text = DeviceInfoHelper.getAndroidVersion()
        binding.tvApiLevelValue.text = "API ${DeviceInfoHelper.getApiLevel()}"
        binding.tvScreenSizeValue.text = DeviceInfoHelper.getScreenSize(context)
        binding.tvBuildNumberValue.text = DeviceInfoHelper.getBuildNumber()

        // Storage Information
        binding.tvRamValue.text = "${DeviceInfoHelper.getAvailableRAM(context)} / ${DeviceInfoHelper.getTotalRAM(context)}"
        binding.tvInternalStorageValue.text = "${DeviceInfoHelper.getUsedInternalStorage()} / ${DeviceInfoHelper.getTotalInternalStorage()}"
        binding.tvSdCardValue.text = DeviceInfoHelper.getSDCardStatus()

        // Battery Information
        binding.tvBatteryLevelValue.text = DeviceInfoHelper.getBatteryLevel(context)
        binding.tvBatteryHealthValue.text = DeviceInfoHelper.getBatteryHealth(context)
        binding.tvBatteryTempValue.text = DeviceInfoHelper.getBatteryTemperature(context)
        binding.tvChargingStatusValue.text = DeviceInfoHelper.getChargingStatus(context)

        // Display Information
        binding.tvResolutionValue.text = DeviceInfoHelper.getScreenResolution(context)
        binding.tvDensityValue.text = DeviceInfoHelper.getScreenDensity(context)
        binding.tvRefreshRateValue.text = DeviceInfoHelper.getRefreshRate(context)

        // CPU/Hardware Information
        binding.tvProcessorValue.text = DeviceInfoHelper.getProcessorInfo()
        binding.tvCoresValue.text = "${DeviceInfoHelper.getCpuCores()} Cores"
        binding.tvArchitectureValue.text = DeviceInfoHelper.getCpuArchitecture()

        // Network Information
        binding.tvCarrierValue.text = DeviceInfoHelper.getCarrierName(context)
        binding.tvNetworkTypeValue.text = DeviceInfoHelper.getNetworkType(context)
        binding.tvSimStatusValue.text = DeviceInfoHelper.getSimStatus(context)
    }

    private fun setupCleanNowButton() {
        binding.btnCleanNow.setOnClickListener {
            // Navigate to junk cleaner
            findNavController().navigate(R.id.junkCleanerFragment)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
